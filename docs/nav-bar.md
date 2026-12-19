# The nav bar: pure Compose UI, wired up by one view

The bar drawn over the system's navigation bar is Compose. The package `nav` splits it in two, and the split is the rule: **the composables are pure UI,
and the root view does all the wiring to Android.**

## The composables: pure UI

`NavBarContent(state, callbacks)` and the parts it is made of (`NavBarButton`, `NavBarAppButton`) are stateless. State goes in, touches come out:

- `NavBarState`: everything the bar shows (the apps, the search results, the voice state, a call going on).
- `NavBarCallbacks`: what a touch does. It only *reports* the touch.
- `NavBarApp`: an app as the bar shows it, with its icon as an **`ImageBitmap`**.

They do not know about `View`, `Context`, windows, the accessibility service or its overlay, haptics, `Drawable` or screen coordinates (no `LocalView`,
no `Haptics`, no `getLocationOnScreen`), so they stay previewable and could be shared. Colours come from `AppTheme.current` (`navBar`, `onNavBar`,
`navBarCall`, `navBarListening`, black and white in light and dark alike).

Each composable is in its own file with its `@Preview`s (`Preview`, `PreviewSearching`, ...) wrapped in `AppTheme`, built from `NavBarMockData`, which is
the only place with fake apps. A long press reports the left edge of the button *in its window*, in px, and nothing more.

## The root: `NavBarView`

`NavBarView` is the one place that knows about Android. It is the root view of the overlay window the accessibility service adds, and it:

- hosts the `ComposeView`, and gives it the owners a window of a service does not have: a lifecycle owner (resumed on attach, back to created on detach,
  destroyed by `destroy()`), a saved-state owner and a view-model-store owner, set on the root view;
- keeps the old API of the view (`onSearch`, `onApp`, `showResults`, `setApps`, ...), so the service does not know the bar is Compose;
- turns a touch into feedback: it calls `Haptics.tap(this)` or `Haptics.longPress(this)` before it hands the touch on;
- turns the window position of a long press into one on the screen (`getLocationOnScreen`), which the menus line up with;
- decides what the circle does: opens the search, closes it, a second tap soon after goes to the previous app, or stops the voice session;
- turns the apps of Android (`RecentApps.App`, with a `Drawable`) into `NavBarApp`s, and back: `NavBarIcons` draws each icon once into an `ImageBitmap` at the
  size of an icon in the bar and keeps it while the drawable is the same, and the view remembers the `RecentApps.App` of each package to give back.

## Windows and the system's bar

- **The bar window is added once and never touched again** while the service runs. Removing it, even to add it again at once, shows the system's own
  navigation bar for a moment and makes Compose start from nothing (a blank frame, then the first composition). So nothing may re-add it, and its composition
  ends only with its lifecycle (`ViewCompositionStrategy.DisposeOnLifecycleDestroyed`), not when the view is detached.
- The search window (the panel and a tap-to-close area) ends where the bar starts (`screenHeight - barHeight`, like the menus), so it never has to be
  put under the bar by re-adding the bar. The panel sits at the bottom of that window.

## Speed: what the bar must not do

The bar has to answer a touch, and a key typed in the search, at once. So:

- **No animation per item or per change.** Every key typed changes the list of matches, so an animation per change (`animateItem`, a slide or a colour fade
  per icon) costs more than it gives and made the bar feel slow. The only animations are the opening and the closing of the search, each **one** `Animatable`
  shared by all (`AppButtons`), and they happen once, not per key.
- **Opening:** the icons that were showing stay where they are and gain their colours (they read the animation: three at most), and the other matches fade in (they only
  read it in the draw phase, a `graphicsLayer` alpha, so no recomposition). The recent apps and the matches are **one keyed `LazyRow`**, so that the icons that
  were showing are the same items in both; a row for each (a branch of the composition) makes the icons vanish and come back, which shows as a flash.
  The animation is made in the same pass as the search state (`remember(searching)`), so the matches never show whole for a frame first.
- **Closing is a cross-fade**, which covers every case with one rule: the matches (what the search showed last, `LastSearch`) are held on screen and fade out, over the grey
  recent apps, which are under them from the first frame. Where a match is over the same app (no typing, no scrolling: the first three), the recent app under it is
  not faded, so all that happens is that the colour goes; the other matches just fade away. A recent app that would be somewhere else (typed, or scrolled: the list's
  position is read when the search ends) fades in while the matches fade out. When it is done the list goes back to its start and the held matches are let go.
- **No drawing of icons on the main thread.** Turning a drawable into an `ImageBitmap` is slow (an adaptive icon takes a moment). `NavBarIcons` is thread
  safe, and the service loads the apps of the search as soon as the bar is up and draws all their icons ahead on a background thread (`loadSearch`), so the
  first key of the first search finds them ready and the matches cost a map lookup.

## Speed: opening the search and typing

- **The bar changes first.** `openSearch` flips the bar to the search at once, so its animation starts on the next frame, and adds the search window
  only two frames later (`afterFrames`), when the window and the first drawing of the keys cannot fall in the first frames of the animation. The panel is made
  ahead of time (`prepareSearchPanel`, while nothing else is going on) and a new one after each search, so opening it only adds the window.
- **Matching is off the main thread.** A letter or two matches most of the apps, and scoring and sorting them (and drawing their icons, `NavBarView.prepare`) on the
  main thread made the first key (and the first after deleting everything) show late: that key is drawn in the frame that waits for the main thread. The key
  is shown at once, the matches follow a moment later, and a newer key replaces an older one still being worked out (`matchGeneration`).

- **The keyboard slides.** It slides up from the bottom when the search opens (`slideIn`: set up in a pre-draw listener, so it is never drawn in place first) and down
  again when it closes (`closeSearch`: the window is removed when the slide ends). It slides out of sight behind the bar, because its window ends where the bar starts.
  Closing because the service stops or the phone locks removes the window at once, without the slide.

- **A button is light.** The matches are a long list that is scrolled, and each button is composed as it comes into view, so `NavBarButton` is one `pointerInput`
  (`detectTapGestures`), one `semantics` (for accessibility: role, description, click and long click) and one `drawBehind` for the plate and the pressed circle,
  whose `pressed` state is only read when drawing, so a press recomposes nothing. It has no `combinedClickable`, interaction source, indication or clip, and
  works out its position in the window only when a long press asks for it. The list is given a layer only while it fades out, never while it scrolls.

## The keyboard

The spacebar and backspace, either end of the bottom row, are the same size as the cancel key and the app key above them (a square of `TOP_KEY_DP`) and on
the same two edges, so the keyboard is symmetrical. The letters keep the cells of the rows above (the width of a cell is the width of the row over the keys of
the longest row), so each is under its column, and the room left either side of them is empty.

The icons of the keys are Material icons, solid and white, as vector drawables (`ic_nav_*`): `backspace`, `space_bar`, `close` and `block` (nothing to open). New ones are Material too.

## Adding to the bar

- A new thing to show goes in `NavBarState` as plain data (an `ImageBitmap`, not a `Drawable`; a `Dp` or px, not a view).
- A new touch goes in `NavBarCallbacks`; `NavBarView` gives it its haptics and makes it work.
- If a composable needs a `View`, a `Context` or a screen position, the need belongs in `NavBarView` instead.
- A significant part is a composable of its own, in its own file, with a preview and its fake data in `NavBarMockData`.
- The search panel, the circle menu and the app menu are still plain views (`SearchPanelView`, `CircleMenuView`, `AppMenuView`). Moving the search panel is the second step.

## The start: first frame first

Only what the first frame needs happens between adding the bar window and its first frame; the rest of `sync()` waits until that frame has been **committed**
(`NavBarView.onFirstFrame`, then `startAfterFirstFrame`; a fallback after 3 s covers a bar that never draws, hidden on the lock screen): the voice and call state, the edge
swipes and the spare search panel. The loads of the recent apps and the search are threads, so they start at once. Waiting a number of frames is not enough: the first
frame of a cold start takes ~450 ms to compose, so the frames counted were not the first frame, and the work fell between its draw and its commit (measured on a Pixel 5: it
made that commit take 300 ms). Anything new in `sync()` goes in `startAfterFirstFrame` unless the first frame shows it.

## Timing the start (debug builds only)

`StartTiming` marks the points on the start path with `SystemClock.elapsedRealtime` and logs, with `Logger.i` (tag `StartTiming`, only when `BuildConfig.DEBUG`), one
line with the gap between them once the first frame is out and the recent apps are in: `connected` -> `syncStart` -> `barCreateStart` -> `barCreated` -> `barAdded` ->
`syncDone` -> `composed` (the first composition applied: a `SideEffect` in `NavBarView`'s `setContent`) -> `firstDraw` (the first draw after that) -> `frameCommitted`
(Android 10 and later; the frame is on its way to the screen) and `appsLoaded` -> `appsSet` (the recent apps arriving: the bar first shows with none). The cost of
`loadSearch` (loading, then drawing the icons, on a background thread) and `prepareSearchPanel` (on the main thread, next to the first frame) are logged on their own
lines with when they ran, once per start. The composables know nothing of it: the marks are in `NavBarView` and the service. Not for release builds, and not a place for
other logging.

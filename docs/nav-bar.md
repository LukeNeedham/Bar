# The nav bar and the search panel: pure Compose UI, wired up by one view each

The bar drawn over the system's navigation bar, and the search panel (the keyboard above it), are Compose. The package `nav` splits each in three layers, and the split is the rule:
**the composables are pure UI, the root view does all the wiring to Android, and a base class gives the root view what Compose needs to run in a window of a service.**

```
BarAccessibilityService     adds and removes the window, decides when (open, close, slide); knows nothing of Compose
  └─ NavBarView / SearchPanelView     the ROOT VIEW of the window: wiring only (haptics, positions, the query, what a tap does)
       │  extends ComposeWindowView   the BASE CLASS: lifecycle, saved-state and view-model-store owners, and createComposeView { }
       └─ ComposeView ─ NavBarContent / SearchPanelContent     PURE UI: state in, callbacks out; all drawing and layout
```

- **Composables** (`*Content`, their parts): everything the user sees and how it is laid out. No `View`, `Context`, haptics or screen positions.
- **Root view** (`NavBarView`, `SearchPanelView`): holds the state (`mutableStateOf`), builds the callbacks that turn a reported touch into feedback and an action, and keeps the
  plain-Kotlin API the service calls. It is the only code that knows about Android *and* about the composables.
- **`ComposeWindowView`**: the plumbing, written once (below). Nothing of the app is in it.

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

- hosts the `ComposeView`, with the owners a window of a service does not have (lifecycle, saved state, view model store), which it gets by extending `ComposeWindowView`;
- keeps the old API of the view (`onSearch`, `onApp`, `showResults`, `setApps`, ...), so the service does not know the bar is Compose;
- turns a touch into feedback: it calls `Haptics.tap(this)` or `Haptics.longPress(this)` before it hands the touch on;
- turns the window position of a long press into one on the screen (`getLocationOnScreen`), which the menus line up with;
- decides what the circle does: opens the search, closes it, a second tap soon after goes to the previous app, or stops the voice session;
- turns the apps of Android (`RecentApps.App`, with a `Drawable`) into `NavBarApp`s, and back: `NavBarIcons` draws each icon once into an `ImageBitmap` at the
  size of an icon in the bar and keeps it while the drawable is the same, and the view remembers the `RecentApps.App` of each package to give back.

## `ComposeWindowView`: the base of every Compose window

A window the service adds has no activity, so it has no lifecycle, saved-state or view-model-store owner, and Compose looks for them on the **root view of the window**.
`ComposeWindowView` is that root: a `FrameLayout` that is all three owners and sets them on itself (the lifecycle is resumed on attach, back to created on detach, and
destroyed by `destroy()`), and `createComposeView { }` makes a `ComposeView` in `AppTheme` whose composition ends only with that lifecycle. `NavBarView` and `SearchPanelView`
extend it, as do the two menus: it holds no wiring of its own, and the composables never see it.

Why the root view: Compose finds the owners by looking from its `ComposeView` up to the root view of the window, so the view added to the `WindowManager` has to be the one that holds them.
A plain layout as the window's root, with the owners on a view inside it, is not found (not tested here; this is how Compose looks them up, and why the search panel is the root of its
window and not a child of one). The composition must not end when the view is detached (the service may take a window off), only with the lifecycle, hence `DisposeOnLifecycleDestroyed`.

### Adding a Compose window

1. The pure UI first: `XContent(state, callbacks)`, `XState`, `XCallbacks`, each in its own file, with a `@Preview` in `AppTheme` built from an `XMockData`. No `View`, `Context` or haptics.
2. The root: `class XView(context) : ComposeWindowView(context)`. It holds `private var state by mutableStateOf(XState())`, makes the callbacks (`Haptics.tap(this)` first, then the action),
   and in `init` adds `createComposeView { XContent(state, callbacks) }`. It keeps whatever API the service needs (`showX(...)`, `onClose`, ...) in plain Kotlin types.
3. The service adds the `XView` itself to the `WindowManager` (it is the window's root) and calls `destroy()` after removing it. Never remove and re-add the bar window.
4. Make anything slow (icons, matching) off the main thread, and hand the root the finished result.

## The search panel

Same split as the bar. `SearchPanelContent(state, callbacks)` is pure UI, made of `SearchFieldRow` (close key, query, app key), `SearchKeyboard` (the letters, spacebar and
backspace) and `SearchKey`, each in its own file with previews built from `SearchPanelMockData`. `SearchPanelState` is the query and the best match as a `NavBarApp`
(an `ImageBitmap`); `SearchPanelCallbacks` only reports taps (`onType`, `onBackspace`, `onClose`, `onOpen`).

`SearchPanelView` extends `ComposeWindowView` and **is the root of the search window** (the whole area from the top of the screen down to the bar), not only the keyboard: the view
added to the `WindowManager` must be the one that holds the owners (see above), so it cannot be a plain layout with the panel inside it. Its `keyboard` (the `ComposeView`) sits at the bottom; a tap anywhere else in the window closes
the search, and `keyboard.isClickable` makes a tap on the keyboard that no key takes not one of them. It holds the query, gives each tap its `Haptics.tap(this)`, and
`destroy()` ends its lifecycle when the window is removed. `showFirstMatch(NavBarShown?)` takes the matches *already prepared* off the main thread, so the app key's icon is
the bitmap the bar has, never a drawable drawn on the main thread.

- **A key is light** (`SearchKey`, like `NavBarButton`): one `pointerInput` (`detectTapGestures`), one `semantics` node, one `drawBehind` for the plate and the pressed highlight
  (read when drawing only). No `combinedClickable`, no interaction source, indication or clip, no animation per key.
- **The keys' sizes** are as before (50dp tall, 50dp squares on the two edges). The letters of a row take `length / widest row` of the row's width, centred, each key a `weight(1f)`, so
  every letter has the width of a cell of the widest row and no pixel is measured; the spacebar and backspace are drawn over the two ends of the bottom row.
- **Made ahead of time still exists, but it saves less.** Compose composes the keys only when the window is attached, so `prepareSearchPanel` now saves the building of the views and
  their owners, not the first composition, which happens in the first frame of the window (still two frames after the bar changed, so the bar's animation has started).
  Not measured on a device. If the first frame of the slide drops, the next step is to add the window ahead of time, hidden.
- **The slide** moves `keyboard` (not the window): `slideIn` in a pre-draw listener, `closeSearch` slides it down and then removes the window and calls `destroy()`.

## The menus

The long press on the circle (`CircleMenuView`: Speak, Tasks) and on an app icon (`AppMenuView`: the app's name, Open, App info, Nicknames, Force stop, Uninstall) are Compose, with the
same three layers. `CircleMenuContent(callbacks)` and `AppMenuContent(state, callbacks)` are pure UI, made of `MenuCard` (the black rounded card with its thin outline) and `MenuItem` (a
row of at least 160dp by 48dp), each in its own file with previews built from `MenuMockData`; `AppMenuState` is the title, `CircleMenuCallbacks` and `AppMenuCallbacks` only report taps.

- **Each view is the root of its window** (`ComposeWindowView`): the whole area from the top of the screen down to the bar, so a tap outside the card closes the menu
  (`setOnClickListener { onClose }`; the card's `ComposeView` is `isClickable`, so a tap on it that no item takes does not close it). The card is `WRAP_CONTENT` at the bottom, and **where it
  sits is the view's alone**: bottom end for the circle, bottom start at `iconLeft` (screen px, at least 8dp) for an app, and 4dp above the bar. No composable knows a position.
- **Haptics** are the view's: each callback is `Haptics.tap(this)` and then the action. The service still does the action (`closeMenu()` first, then open, app info, force stop, ...).
- **Dismissal is the service's, unchanged**: `closeMenu()` removes the window and now calls `destroy()` on the view; the search opening, the lock screen and `removeViews` still call it, and opening
  one menu closes the other. The bar window is never touched.
- **A menu item is light** (`MenuItem`, like `NavBarButton`): one `pointerInput` (`detectTapGestures`) and one `semantics` node, no `combinedClickable`, interaction source or indication.
- **No icons, nothing slow**: the menus show text only, so there is nothing to make off the main thread.
- **The first composition happens in the first frame of the window.** Compose composes only once the window is attached, so a menu cannot be built ahead of time the way the search panel is (a spare view
  would still compose when added). The menus open on a long press, so any slowness would show as a late card. Two things keep it small: the card is five text rows at most, no images, no lists and no animation,
  and the long press has already given its haptic feedback, so the touch is answered before the card shows. Not measured on a device. If the card shows late, the next step is to add the window ahead of
  time, hidden, and show it on the long press (as for the search panel), and to warm the first composition (a `ComposeView` in the bar window's tree that composes a `MenuItem` once).

## Windows and the system's bar

- **The bar window is added once and never touched again** while the service runs. Removing it, even to add it again at once, shows the system's own
  navigation bar for a moment and makes Compose start from nothing (a blank frame, then the first composition). So nothing may re-add it, and its composition
  ends only with its lifecycle (`ViewCompositionStrategy.DisposeOnLifecycleDestroyed`), not when the view is detached.
- The search window (the panel and a tap-to-close area) ends where the bar starts (`screenHeight - barHeight`, like the menus), so it never has to be
  put under the bar by re-adding the bar. The keyboard sits at the bottom of that window.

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
  ahead of time (`prepareSearchPanel`, while nothing else is going on) and a new one after each search, so opening it only adds the window (and composes it: see the search panel).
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
- The search panel follows the same rules: new things in `SearchPanelState`, new touches in `SearchPanelCallbacks`, and anything that needs a `View` in `SearchPanelView`.

## The start: first frame first

Only what the first frame needs happens between adding the bar window and its first frame; the rest of `sync()` waits until that frame has been **committed**
(`NavBarView.onFirstFrame`, then `startAfterFirstFrame`; a fallback after 3 s covers a bar that never draws, hidden on the lock screen): the voice and call state, the edge
swipes and the spare search panel. The loads of the recent apps and the search are threads, so they start at once. Waiting a number of frames is not enough: the first
frame of a cold start takes ~450 ms to compose, so the frames counted were not the first frame, and the work fell between its draw and its commit (measured on a Pixel 5: it
made that commit take 300 ms). Anything new in `sync()` goes in `startAfterFirstFrame` unless the first frame shows it.

## Timing the start (debug builds only)

`StartTiming` marks the points on the start path with `SystemClock.elapsedRealtime` and logs, with `Logger.i` (tag `StartTiming`, only when `BuildConfig.DEBUG`), one
line with the gap between them once the first frame is out and the recent apps are in: `connected` -> `syncStart` -> `barCreateStart` -> `barCreated` -> `barAdded` ->
`syncDone` -> `composed` (the first composition applied: a `SideEffect` in `NavBarView`'s content) -> `firstDraw` (the first draw after that) -> `frameCommitted`
(Android 10 and later; the frame is on its way to the screen) and `appsLoaded` -> `appsSet` (the recent apps arriving: the bar first shows with none). The cost of
`loadSearch` (loading, then drawing the icons, on a background thread) and `prepareSearchPanel` (on the main thread, next to the first frame) are logged on their own
lines with when they ran, once per start. The composables know nothing of it: the marks are in `NavBarView` and the service. Not for release builds, and not a place for
other logging.

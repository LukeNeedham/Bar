# Move the nav bar to Compose

The nav bar (`NavBarView`, and later `SearchPanelView`) is built from plain views, which has led to visual bugs, for example a colour filter leaking between views that shared one icon drawable. Rebuild it in Compose.

- Make the bar one stateless `NavBarContent(state, callbacks)` composable with the same behaviour, driven by one state object, with `@Preview`s for the default, searching and voice states.
- Host it in the accessibility service's overlay window with a `ComposeView`, giving it a lifecycle owner, a saved-state owner and a view-model-store owner by hand.
- Keep: single tap opens search, double tap goes back to the previous app, long press on the circle opens the menu, 48dp touch targets, the keyboard and IME behaviour next to the search panel, and the grey scale icons by default with colour in search mode.
- Watch for regressions in the first-frame cost when the service starts.
- Move the search panel across in a second step, after the bar.
- Fix the visual bugs found along the way.

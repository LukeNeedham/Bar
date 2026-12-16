# Animate waking

## Summary

When Bike Mode is ending, give the user immediate, continuous feedback that the app is waking up and leaving Bike Mode.

## Background

Bike Mode (the black screen started from the Voice commands and Bike Mode page) ends when the user holds the screen with two fingers. Today there is no feedback while they hold, so it is unclear whether the gesture is registering or how much longer they need to hold.

## Desired behaviour

- As soon as the exit gesture starts (two fingers held on the screen), an overlay appears that is fully black, matching the Bike Mode screen.
- While the user keeps holding, the overlay slowly animates from black to fully transparent.
- The animation is proportional to the time remaining: progress is `elapsed hold time / required hold time`, and overlay alpha is `1 - progress`.
- When the required hold time is reached, the overlay is fully transparent and Bike Mode exits.
- If the user lifts their fingers before the hold completes, the exit is cancelled and the overlay returns to black (animated back quickly, or snapped back).

## Notes

- The overlay alpha should be driven directly by the hold timer so the visual and the actual exit moment always agree.
- The overlay must not intercept or interfere with the two-finger gesture detection.
- Consider an easing curve so the first moments give a clearly visible change.
- Moved here from the BikeMode app, which Bar replaces.

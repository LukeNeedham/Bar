# Test record

## Summary

A page for testing voice input, with logs of what happens at each stage, and the option to start Bike Mode without earphones plugged in.

## Desired behaviour

- Bike Mode can be started even when the earphones are not plugged in. It still quits when the earphones are removed.
- The Voice commands and Bike Mode page has a new button for testing voice input. It opens a new page.
- As soon as that page loads, the microphone is activated and the app listens. The user speaks, then presses a **Send** button at the top.
- **Send** sends the text and processes it, then says the response, as it would in Bike Mode.
- The page also shows logs of what is happening in each stage (listening, what was heard, which command it became, the answer).

## Notes

- Moved here from the BikeMode app, which Bar replaces. It was written as one run-on paragraph there; this is the same request, tidied.
- The mic button of the bar already runs one voice command at a time, so the test page can reuse `VoiceSession` and its parts (`SpeechToText`, `IntentParser`, `CommandExecutor`).

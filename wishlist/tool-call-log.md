# Remember every tool call of the language model

## Summary

Every time the language model answers a request with a tool call, Bar keeps what went in, what the model chose and what came out, in a small database on the phone. The user can hand that log to Claude later, to look for a rule in it: why the model picked a tool for a request, and whether the same request can be caught by a fixed phrase of the command book instead, which is instant, free and offline.

## Desired behaviour

**What is kept.** One row for each request that goes to the language model (`LlmClient.route`) and ends in a tool call:
- the time, and which model answered (its name and provider from the Models page);
- the transcript exactly as it came from the speech engine, and the transcript as the command book saw it after cleaning (so it shows why no phrase fitted);
- the tool the model called and its arguments as the JSON it sent;
- what became of it: the `VoiceCommand` it turned into (or that the tool was unknown or its arguments were out of range), and whether it ran or failed.

A request that the model answered in words (no tool) is kept too, marked as a reply with its text, since "why was this not a command" is as useful as "why was it". A request where the model could not be reached is not kept.

**Where.** A Room table in its own database file (Bar's Room rules apply: the migrations both ways, the debug-only downgrade, the copy aside), or the existing conversation log if it fits without bending it. It is a cache, not history to show: the oldest rows go when there are more than a few thousand, and it never leaves the phone by itself.

**Getting it out.** A button on the Voice commands settings page (or the debug page) that exports the log as one plain text or Markdown file, and shares it (the share sheet), in a form that can be pasted to Claude: one block per request with the transcript, the cleaned text, the tool and arguments, and the command it became. A button to clear the log. The log has a switch on the same page, on by default, because the transcripts are what the user said.

**Not in this item.** No analysis in the app and no rules made by it: finding the pattern, and writing the new phrases of the command book (`CommandDefinitions`), is done by Claude from the exported file, in a PR of its own.

## Notes

- The place to record is `CommandExecutor.route`, where the tool call and `VoiceTools.toCommand` meet; a small `ToolCallLog` class the executor calls, so the executor does not grow, with a fake in the tests.
- Unit tests for the repository (add, trim to the limit, clear) and for the export text, and one for the executor recording a tool call, a reply and an unknown tool.
- Keep it to Bar's own rules: one public composable per file, each new UI section a small stateless composable with previews, text in `strings.xml`.

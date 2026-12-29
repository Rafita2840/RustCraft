# <Task ID>: <Short title>

<Task ID> from `docs/PLAN.md` (<phase/section>). One or two sentences on what this adds and why.

## What changed

**<Feature or area>** (`package/ClassName`, `other/ClassName`)
- What it does, in plain words. Mention config keys, saved data, packets and anything that changes behaviour.

**<Another area>** (`package/ClassName`)
- ...

**Datagen, config, commands** (delete if not touched)
- Item models, lang entries, config sections, commands.

**Tests**: <old count> → <new count> game tests: what the new ones cover.

**Docs**: `docs/STATUS.md` (what was updated), `README.md` (if touched).

## Notes

- Decisions, trade-offs and known limitations a reviewer should know about.
- Placeholders (textures, values) that still need replacing.

## Not in this PR

- What was left out on purpose and which task covers it.

## Testing

- [ ] `./gradlew runDatagen` (only if models or lang entries changed)
- [ ] `./gradlew build`
- [ ] `./gradlew runGametest` (<N> tests)
- [ ] In-game: <what to do and what to check>
- [ ] In-game: <edge case, e.g. creative players or a disabled game rule are not affected>
- [ ] CI passes, including the datagen check

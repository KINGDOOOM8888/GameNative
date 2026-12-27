# Remote announcement

The launcher checks this file when its main screen starts. Editing this JSON file updates the announcement for existing installations; no new APK is required.

## Fields

- `enabled`: set to `true` to display the announcement, or `false` to turn it off.
- `id`: give every new announcement a new ID. With `showOnce: true`, each device displays that ID only once.
- `title`: dialog title.
- `content`: announcement text. Use `\n` for line breaks.
- `buttonText` and `buttonUrl`: optional action button. Only HTTPS URLs are accepted. Leave both empty to hide it.
- `dismissText`: close button label.
- `showOnce`: `true` means once per announcement ID on each device; `false` means on every app launch.

## Publish or change an announcement

1. Open `remote-announcement.json` on the `laoda-remote-popup` branch.
2. Choose **Edit** and change the JSON values. Keep valid JSON syntax and use a new `id` for a new announcement.
3. Commit the change to this branch. Existing builds read the updated file the next time the launcher starts.

The starter configuration is disabled so that a test notice is not shown to users before you publish one.

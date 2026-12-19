# Voice Stickers — WhatsApp-integrated sound stickers for v1.6.1

This feature is intended to make each sticker and its optional audio a single native WhatsApp sticker message, not two separately shared attachments.

## Confirmed WhatsApp support
- WhatsApp's official sticker-app documentation now supports an optional sound for each sticker in a pack.
- Official minimum versions stated in WhatsApp's Sticker Sounds wiki: Android 2.26.48.10+ and iOS 2.26.48.23+ (feature availability can still depend on rollout/account state).
- The sticker pack is added through the normal Add to WhatsApp flow. WhatsApp obtains both the image and optional sound from the sticker app's ContentProvider.
- Each sticker can have one optional sound; a pack may contain both sound and silent stickers. The pack must still follow WhatsApp's static-versus-animated pack rule.
- Older WhatsApp versions ignore the sound metadata and add the pack without sound. Invalid/unreadable sound data can cause the complete pack import to be rejected on supported versions.

Official reference: https://github.com/WhatsApp/stickers/wiki/Sticker-Sounds
Android integration guide: https://github.com/WhatsApp/stickers/blob/main/Android/README.md#sticker-sounds

## Required WhatsApp sound format and limits
- Preferred: Opus audio in an Ogg container with the `.opus` extension.
- Alternative: AAC audio in an MP4 container with the `.m4a` extension. The file must not contain an MP4 edit list.
- Each sound must be 10 seconds or shorter and no larger than 256 KB; WhatsApp recommends 100 KB or smaller.
- Mono audio with normalized loudness is recommended.
- Sound filenames must be no longer than 128 characters and must not contain `/` or `..`.
- Update `image_data_version` whenever a sound is added, replaced, or removed, even if the image has not changed.

## Android ContentProvider contract
1. Add the optional `sticker_sound_file_name` column to the cursor returned by `<authority>/stickers/<pack_identifier>`.
2. Return the sound filename for stickers with sound; return null or an empty string for silent stickers.
3. Serve the sound bytes through the existing `<authority>/stickers_asset/<pack_identifier>/<sound_file_name>` endpoint, using the same read-only asset/file-descriptor flow as sticker images.
4. Keep the existing `com.whatsapp.sticker.READ` provider permission and the normal explicit Add to WhatsApp intent confirmation.
5. When serving files from APK assets, mark `.webp`, `.opus`, and `.m4a` as `noCompress`. For app-private generated files, serve a read-only file descriptor and validate every filename against the pack's metadata.

## App experience
- The pack editor provides an optional sound for every sticker: record voice, select an audio file, preview, trim, replace, or remove.
- The sticker card shows a sound indicator and plays the audio when tapped inside this app.
- The Add to WhatsApp flow installs the same sticker pack with sound metadata, allowing WhatsApp to send it as one sticker message with sound on supported versions.
- Silent stickers remain supported.
- Keep a clear compatibility note for older WhatsApp versions, which will add the stickers without sound.

## Audio recording implementation status
- Added `VoiceStickerAudio.kt` with local recording and playback helpers.
- Android 10+ recording uses Opus in Ogg (`.opus`) at 48 kHz / 32 kbps, with a 10-second and 256-KB cap.
- Older Android versions fall back to AAC in MP4 (`.m4a`). Before exposing those files to WhatsApp, implement and test validation that rejects MP4 files containing an edit list; do not silently send invalid M4A assets.
- Runtime `RECORD_AUDIO` permission UI, file picker/trimming, persistent sticker-to-audio association, ContentProvider metadata/asset serving, backup integration, and automated tests remain to be implemented.

## Release gates
- Do not merge or publish until the provider exposes the exact sound column and serves sound files correctly.
- Extend backup export/import to include sound files with strict path, extension, file-size, duration, and total-archive checks. Old backups must remain importable.
- Deleting a sticker or pack must remove linked sound assets safely.
- Test Add to WhatsApp, pack update/versioning, and playback on physical devices with supported WhatsApp Android and WhatsApp Business versions.
- Test a device with an older WhatsApp version and verify the pack still adds silently.
- Do not claim v1.6.1 is ready until Android tests and real WhatsApp import/playback tests pass.
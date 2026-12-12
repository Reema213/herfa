# Herfa (حرفة)

An offline Android catalog of traditional Saudi handicrafts.

CS 526 – Mobile Application Programming, Group 7FS4, submitted to Ms. Maha Nasser, CCSIT-IAU.

## About

Herfa gathers traditional Saudi crafts in one Arabic catalog that works without internet. Users browse the crafts, open a craft to see its description, tools, region and picture, search by name, filter by region, or let the app select their region from the phone's location. A PIN-protected admin mode lets an administrator add, edit and delete crafts. All data is stored on the device in a Room (SQLite) database, which starts with 12 crafts from the five regions of Saudi Arabia.

## Features

- Catalog of all crafts (RecyclerView, LiveData)
- Craft details with a share button (implicit `ACTION_SEND` intent)
- Search by name and filter by region, separately or together
- "My region" button using Location Services
- Admin mode with a PIN: add, edit and delete crafts
- Offline database with 12 starting crafts
- Arabic, right-to-left interface

## Built with

Java, Android Studio, minimum SDK 24 (Android 7.0), target SDK 37.
Only components from the CS 526 labs: explicit and implicit intents, saved instance state, menus and dialogs, radio buttons, SharedPreferences, Room with ViewModel and LiveData, AsyncTask, and Location Services.

## How to run

1. Clone the repository and open it in Android Studio.
2. Let Gradle sync finish.
3. Run the app on an emulator or a phone with Android 7.0 or later.
4. Admin PIN: `1234`.

If an older version of the app is already installed, uninstall it first: the 12 starting crafts are added only when the database is created for the first time.

## Team

- Reema Aljaber
- Reham Khaled
- Lena Alqahtani
- Wadha Saud AlBaker
- Reema AlMulla
- Layan Altamimi

## Credits

Craft information comes from UNESCO, Saudipedia and Saudi newspapers; the full list is in the project report.

Craft photos from Wikimedia Commons:

| Image | Author | License |
|---|---|---|
| palm_weaving.png | صالح العبد السلام | CC BY 3.0 |
| pottery.png | صالح العبد السلام | CC BY 3.0 |
| bisht.png | Saudi Press Agency | CC BY-SA 4.0 |
| najdi_door.png | Bruno Girin | CC BY-SA 2.0 |
| rawashin.png | Francisco Anzola | CC BY 2.0 |
| misbaha.png | لا روسا | CC BY-SA 4.0 |
| qatt.png | Richard Mortel | CC BY 2.0 |
| janbiya.png | Richard Mortel | CC BY 2.0 |
| sadu.png | Di7ane | CC BY-SA 4.0 |
| bait_alshaar.png | Tom and Linda Anderson | Public domain |
| dallah.png | Justwiki | CC0 |

kharazah.png: Saudi Press Agency, news article N1980352 (Oct. 15, 2023).

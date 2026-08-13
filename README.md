# WhiteNoise 
## Now written in Kotlin!!!

Basically the same app as in [this repo](https://github.com/Moderina/WhiteNoise/) except in Kotlin with much cleaner code and less dependencies.

### Cover art Image
Before it used Google Search for that but it needed google API key. Now i use coverartarchive.org to fetch them - no API key required.

### Lower Android API
i lowered required Android API level to 31 so i could test it on my older phone -> more devices compatible :D

### Youtube searching & streaming
Currently app still allows to play/watch yt videos inside it using Youtube IFrame Player API, but searching goes thru YouTube Data API which requires a personal key. 

### Dedicated server
Searching and streaming music is now possible thru a self-hosted [Backend](https://github.com/Moderina/Server-for-WhiteNoise)(in development). The server is the only one handling search and streaming audio, so no need for API key in the app.

# README.md from original repo

## Music Player App for Android 15

This music app is built for simplicity of usage with many useful features:
- auto title and artist parser
- pagination of music list for better performance and responsiveness
- customizability (each song can have its own unique color for background)
- related image to song online finder
- youtube search and play

![SongList View](https://github.com/Moderina/WhiteNoise/blob/a18f982d0432eb38230ae43ac5e80c34b5497601/screenshots/Screenshot_20250610-101845.png)
![Song Editor](https://github.com/Moderina/WhiteNoise/blob/a18f982d0432eb38230ae43ac5e80c34b5497601/screenshots/Screenshot_20250610-101914.png)
![Song PLayer](https://github.com/Moderina/WhiteNoise/blob/a18f982d0432eb38230ae43ac5e80c34b5497601/screenshots/0001-0265.gif)
![YT Search](https://github.com/Moderina/WhiteNoise/blob/a18f982d0432eb38230ae43ac5e80c34b5497601/screenshots/screen-20250610-102652.gif)

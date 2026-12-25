# Shootout Controller
Shootout Controller is an application targeted towards (field) hockey technical officials, to assist in the controlling and administration of penalty shootouts.

Functionality includes
- Either timed or untimed modes (so officials can use their own timers if they wish)
- A built in timer
- The ability to view all shots at the end of the game
- Automatic switching to sudden death, and handling of the different team order automatically
- Score tracking and win checking

## How to install

### Step 1: Download the APK on Your Phone

1. Tap Releases (you may need to scroll down on the mobile layout to find it).
2. Tap Assets under the latest release version, then tap the .apk file to download it.

### Step 2: Allow Unknown Apps & Install

1. Once the download finishes, tap the Open notification at the bottom of your screen (or open your phone's Files / My Files app and go to Downloads).
2. Tap the .apk file.
3. If prompted with "For your security, your phone currently isn't allowed to install unknown apps from this source":
	• Tap Settings on the popup.
	• Toggle on Allow from this source.
	• Tap the Back arrow to return to the installer.
4. Tap Install.

(Note: Because this is a self-signed app not downloaded from the Google Play Store, Google Play Protect may show a warning saying "Unknown developer" or "Blocked by Play Protect." Tap More details > Install anyway to proceed.)

## How to use
Select the mode you wish to use - either timed or untimed. Regardless of the option you select, you will first be prompted to enter the player numbers of those taking shots. The order of the players in this menu does not matter.

You can also input a team name and goalkeeper number, although these are optional (in the case of a blank team name, it will be substituted with Team 1/2).

#### Timed version
- Pick the shot taker
- Start the timer
  - For shots that complete prior to timer completion: First, stop the timer. Then click the timer numbers (the text will have changed) to input the result.
- When the timer runs down, select the result.
- Then, repeat.
#### Untimed version
- Pick the shot taker
- Select "Record shot" to input the result of the shot
- Then, select the next shot taker

### Sudden Death
The logic for sudden death works automatically - the team order will be reversed every 5 shots (including the first instance of sudden death), and the win conditions are assessed automatically on the completion of each shot

## Running tests

Run the local shootout-state tests with:

```sh
sh gradlew testDebugUnitTest
```

Run the Espresso application flows on a connected Android device or emulator with:

```sh
sh gradlew connectedDebugAndroidTest
```

package com.example.shootoutcontroller;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class ShootoutFlowTest {

    @Rule
    public ActivityScenarioRule<HomeActivity> home = new ActivityScenarioRule<>(HomeActivity.class);

    @Test
    public void untimedFlowUsesSelectedStartingTeamAndRecordsShots() {
        startUntimedShootout("Tigers");
        onView(withText("#21")).inRoot(isDialog()).perform(click());
        onView(withId(R.id.txt_current_team)).check(matches(withText("Current team: Tigers")));
        onView(withId(R.id.txt_current_player)).check(matches(withText("Current player: #21")));

        onView(withId(R.id.btn_record)).perform(click());
        onView(withText("Retake")).inRoot(isDialog()).perform(click());
        onView(withId(R.id.txt_current_player)).check(matches(withText("Current player: #21")));

        onView(withId(R.id.btn_record)).perform(click());
        onView(withText("Missed")).inRoot(isDialog()).perform(click());
        onView(withText("#11")).inRoot(isDialog()).perform(click());
        onView(withId(R.id.txt_current_team)).check(matches(withText("Current team: Falcons")));

        onView(withId(R.id.btn_record)).perform(click());
        onView(withText("Successful")).inRoot(isDialog()).perform(click());
        onView(withId(R.id.text_score)).check(matches(withText("Score: 1 - 0")));
        onView(withText("#22")).inRoot(isDialog()).perform(click());
        onView(withId(R.id.txt_current_team)).check(matches(withText("Current team: Tigers")));
    }

    @Test
    public void timedFlowStartsAndPausesTimerForSelectedFirstTeam() {
        onView(withId(R.id.btn_start_with_timing)).perform(click());
        enterTeam("Falcons", new String[]{"11", "12", "13", "14", "15"});
        enterTeam("Tigers", new String[]{"21", "22", "23", "24", "25"});
        onView(withText("Falcons")).inRoot(isDialog()).perform(click());
        onView(withText("#11")).inRoot(isDialog()).perform(click());
        onView(withId(R.id.txt_current_team)).check(matches(withText("Current team: Falcons")));
        onView(withId(R.id.btn_start_stop)).check(matches(withText("Start Time"))).perform(click());
        onView(withId(R.id.btn_start_stop)).check(matches(withText("Stop Time"))).perform(click());
        onView(withId(R.id.btn_start_stop)).check(matches(withText("Start Time")));
        onView(withId(R.id.btn_restart)).check(matches(isDisplayed()));
    }

    @Test
    public void untimedShootoutDeclaresWinnerWhenLeadCannotBeCaught() {
        startUntimedShootout("Falcons");
        int falconsPlayersUsed = 0;
        int tigersPlayersUsed = 0;

        for (int shot = 0; shot < 9; shot++) {
            boolean falconsShot = shot % 2 == 0;
            int playerNumber;
            String result;
            if (falconsShot) {
                playerNumber = 11 + falconsPlayersUsed++;
                result = "Successful";
            } else {
                playerNumber = 21 + tigersPlayersUsed++;
                result = tigersPlayersUsed <= 3 ? "Successful" : "Missed";
            }
            onView(withText("#" + playerNumber)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.btn_record)).perform(click());
            onView(withText(result)).inRoot(isDialog()).perform(click());
        }

        onView(withText("Falcons wins!")).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText("5 - 0")).inRoot(isDialog()).check(matches(isDisplayed()));
    }

    @Test
    public void teamEntryRequiresPlayerNumbersAndRejectsDuplicates() {
        onView(withId(R.id.btn_start_without_timing)).perform(click());
        onView(withId(R.id.btn_edit_team_next)).perform(click());
        onView(withId(R.id.player1_number)).check(matches(hasErrorText("Required")));

        onView(withId(R.id.player1_number)).perform(replaceText("11"));
        onView(withId(R.id.player2_number)).perform(replaceText("11"));
        onView(withId(R.id.player3_number)).perform(replaceText("13"));
        onView(withId(R.id.player4_number)).perform(replaceText("14"));
        onView(withId(R.id.player5_number)).perform(replaceText("15"), closeSoftKeyboard());
        onView(withId(R.id.btn_edit_team_next)).perform(click());
        onView(withId(R.id.player2_number)).check(matches(hasErrorText("Number already used")));
    }

    private void startUntimedShootout(String startingTeam) {
        onView(withId(R.id.btn_start_without_timing)).perform(click());
        enterTeam("Falcons", new String[]{"11", "12", "13", "14", "15"});
        onView(withText("Edit Team 2")).check(matches(isDisplayed()));
        enterTeam("Tigers", new String[]{"21", "22", "23", "24", "25"});
        onView(withText(startingTeam)).inRoot(isDialog()).perform(click());
    }

    private void enterTeam(String name, String[] playerNumbers) {
        onView(withId(R.id.team_name)).perform(replaceText(name));
        int[] fields = {R.id.player1_number, R.id.player2_number, R.id.player3_number,
                R.id.player4_number, R.id.player5_number};
        for (int i = 0; i < fields.length; i++) {
            onView(withId(fields[i])).perform(replaceText(playerNumbers[i]));
        }
        onView(withId(fields[fields.length - 1])).perform(closeSoftKeyboard());
        onView(withId(R.id.btn_edit_team_next)).perform(click());
    }
}

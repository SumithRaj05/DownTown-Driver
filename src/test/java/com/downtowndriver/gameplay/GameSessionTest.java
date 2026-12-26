package com.downtowndriver.gameplay;

import com.downtowndriver.GameConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionTest {
    @Test
    void accumulatesDistanceAndSpeedScore() {
        GameSession s = new GameSession(0);
        s.reset(100f);
        // 10 seconds at 50 m/s => 500 m and near-top speed.
        for (int i = 0; i < 600; i++) {
            float z = 100f + 50f * (i + 1) / 60f;
            s.update(1f / 60f, z, 50f, GameConfig.MAX_SPEED);
        }
        assertEquals(500f, s.getDistance(), 0.01f);
        assertEquals(500, s.getDistanceScore());
        assertTrue(s.getSpeedScore() >= 180 && s.getSpeedScore() <= 190,
            "Speed score should accrue near 20 pts/sec");
        assertEquals(0f, s.getElapsed() - 10f, 0.001f);
        assertEquals(0, s.updateDistrict());
        assertEquals(1, s.getDistrict());
    }

    @Test
    void awardsStyleBonusesOnlyForClosePasses() {
        GameSession s = new GameSession(0);
        s.reset(0f);
        assertEquals(GameSession.PassResult.NONE, s.registerPass(false, 1.2f, 40f));
        assertEquals(GameSession.PassResult.CLOSE_OVERTAKE, s.registerPass(false, 0.3f, 40f));
        assertEquals(GameSession.PassResult.NONE, s.registerPass(true, 1.0f, 40f));
        assertEquals(GameSession.PassResult.ONCOMING_DODGE, s.registerPass(true, 0.5f, 40f));
        assertEquals(GameSession.PassResult.NONE, s.registerPass(true, 0.1f, 2f));
        assertEquals(GameConfig.CLOSE_OVERTAKE_POINTS + GameConfig.ONCOMING_DODGE_POINTS, s.getStyleBonus());
        assertEquals(5, s.getOvertakes());
        assertEquals(2, s.getCloseOvertakes());
        assertEquals(1, s.getOncomingDodges());
    }

    @Test
    void districtCrossingGrantsBonusAndChangesName() {
        GameSession s = new GameSession(0);
        s.reset(0f);
        s.update(1f, 1000f, 30f, GameConfig.MAX_SPEED);
        int bonus = s.updateDistrict();
        assertEquals(GameConfig.DISTRICT_BONUS, bonus);
        assertEquals(2, s.getDistrict());
        assertEquals(GameConfig.DISTRICT_NAMES[1], s.getDistrictName());
        assertEquals(0, s.updateDistrict(), "Bonus must only fire once per district");
        // Jumping across two more boundaries in one step should grant both bonuses.
        s.update(1f, 3600f, 30f, GameConfig.MAX_SPEED);
        assertEquals(GameConfig.DISTRICT_BONUS * 2, s.updateDistrict());
        assertEquals(4, s.getDistrict());
    }

    @Test
    void finishTracksAndCommitsHighScore() {
        GameSession s = new GameSession(300);
        s.reset(0f);
        s.update(10f, 200f, 40f, GameConfig.MAX_SPEED);
        int firstScore = s.score();
        assertTrue(firstScore > 300);
        s.registerPass(false, 0.1f, 40f);
        int score = s.score();
        assertTrue(s.finish());
        assertTrue(s.isNewHighScore());
        assertEquals(score, s.getHighScore());

        s.reset(0f);
        s.update(1f, 5f, 5f, GameConfig.MAX_SPEED);
        assertFalse(s.finish());
        assertEquals(score, s.getHighScore());
        assertFalse(s.isNewHighScore());
    }

    @Test
    void formatsTime() {
        assertEquals("00:00", GameSession.formatTime(0f));
        assertEquals("01:05", GameSession.formatTime(65.9f));
        assertEquals("12:34", GameSession.formatTime(754f));
    }
}

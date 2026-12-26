package com.downtowndriver.gameplay;

import com.downtowndriver.GameConfig;

/**
 * Tracks one rush-hour run: distance, speed and style scoring, districts,
 * timers and high-score persistence state.
 */
public final class GameSession {
    public enum PassResult {
        NONE,
        CLOSE_OVERTAKE,
        ONCOMING_DODGE
    }

    private float startZ;
    private int distanceScore;
    private float distanceScoreAccumulator;
    private float speedScoreAccumulator;
    private int speedScore;
    private int styleBonus;
    private int lastWholeMetre;

    private int highScore;
    private boolean newHighScore;

    private int district = 1;
    private float distance;
    private float elapsed;
    private float topSpeedKmh;
    private int overtakes;
    private int closeOvertakes;
    private int oncomingDodges;
    private boolean finished;

    public GameSession(int highScore) {
        this.highScore = Math.max(0, highScore);
        reset(0f);
    }

    /** Start a fresh run anchored at the car's current world Z. High score is preserved. */
    public void reset(float startZ) {
        this.startZ = startZ;
        distanceScore = 0;
        distanceScoreAccumulator = 0f;
        speedScoreAccumulator = 0f;
        speedScore = 0;
        styleBonus = 0;
        lastWholeMetre = 0;
        newHighScore = false;
        district = 1;
        distance = 0f;
        elapsed = 0f;
        topSpeedKmh = 0f;
        overtakes = 0;
        closeOvertakes = 0;
        oncomingDodges = 0;
        finished = false;
    }

    /** Accumulate time, distance and speed points for one simulation step. */
    public void update(float dt, float playerZ, float speed, float maxSpeed) {
        if (finished || dt <= 0f) {
            return;
        }
        elapsed += dt;
        distance = Math.max(0f, playerZ - startZ);
        topSpeedKmh = Math.max(topSpeedKmh, Math.max(0f, speed) * 3.6f);

        // 1 point per metre travelled forward.
        distanceScoreAccumulator = distance;
        int whole = (int) Math.floor(distanceScoreAccumulator);
        if (whole > lastWholeMetre) {
            distanceScore += whole - lastWholeMetre;
            lastWholeMetre = whole;
        }

        // Speed bonus scales up to 20 pts/sec at top speed.
        if (speed > 0f && maxSpeed > 0f) {
            speedScoreAccumulator += Math.min(1f, speed / maxSpeed)
                * GameConfig.SPEED_SCORE_PER_SECOND * dt;
            int gained = (int) speedScoreAccumulator;
            if (gained > 0) {
                speedScore += gained;
                speedScoreAccumulator -= gained;
            }
        }
    }

    /**
     * Update the district for the current distance. Returns the bonus points
     * awarded (zero unless the car just crossed into a new district).
     */
    public int updateDistrict() {
        int target = 1 + (int) Math.floor(distance / GameConfig.DISTRICT_LENGTH);
        if (target > district) {
            int gained = target - district;
            district = target;
            styleBonus += gained * GameConfig.DISTRICT_BONUS;
            return gained * GameConfig.DISTRICT_BONUS;
        }
        return 0;
    }

    /**
     * Register a traffic car passing the player. Close passes earn a style bonus;
     * all passes count toward the overtake tally.
     */
    public PassResult registerPass(boolean oncoming, float lateralGap, float playerSpeed) {
        if (finished) {
            return PassResult.NONE;
        }
        overtakes++;
        if (playerSpeed < GameConfig.MIN_PASS_SPEED) {
            return PassResult.NONE;
        }
        if (oncoming) {
            if (lateralGap <= GameConfig.CLOSE_GAP_ONCOMING) {
                styleBonus += GameConfig.ONCOMING_DODGE_POINTS;
                closeOvertakes++;
                oncomingDodges++;
                return PassResult.ONCOMING_DODGE;
            }
        } else if (lateralGap <= GameConfig.CLOSE_GAP_SAME_DIRECTION) {
            styleBonus += GameConfig.CLOSE_OVERTAKE_POINTS;
            closeOvertakes++;
            return PassResult.CLOSE_OVERTAKE;
        }
        return PassResult.NONE;
    }

    /**
     * Freeze the run and commit the final score against the stored high score.
     *
     * @return true when this run set a new high score
     */
    public boolean finish() {
        if (!finished) {
            finished = true;
            if (score() > highScore) {
                highScore = score();
                newHighScore = true;
            }
        }
        return newHighScore;
    }

    public int score() {
        return distanceScore + speedScore + styleBonus;
    }

    public int getHighScore() {
        return highScore;
    }

    public void setHighScore(int highScore) {
        this.highScore = Math.max(0, highScore);
    }

    public boolean isNewHighScore() {
        return newHighScore;
    }

    public float getStartZ() {
        return startZ;
    }

    public int getDistanceScore() {
        return distanceScore;
    }

    public int getSpeedScore() {
        return speedScore;
    }

    public int getStyleBonus() {
        return styleBonus;
    }

    public int getDistrict() {
        return district;
    }

    public String getDistrictName() {
        return GameConfig.DISTRICT_NAMES[(district - 1) % GameConfig.DISTRICT_NAMES.length];
    }

    public float getDistance() {
        return distance;
    }

    public float getElapsed() {
        return elapsed;
    }

    public float getTopSpeedKmh() {
        return topSpeedKmh;
    }

    public int getOvertakes() {
        return overtakes;
    }

    public int getCloseOvertakes() {
        return closeOvertakes;
    }

    public int getOncomingDodges() {
        return oncomingDodges;
    }

    public boolean isFinished() {
        return finished;
    }

    public static String formatTime(float seconds) {
        int total = Math.max(0, (int) seconds);
        int minutes = total / 60;
        int secs = total % 60;
        return String.format("%02d:%02d", minutes, secs);
    }
}

package com.downtowndriver;

/**
 * Central tuning values for Downtown Driver.
 *
 * <p>All world units are metres and seconds. The boulevard runs along +Z. Lanes
 * with negative X carry oncoming traffic, while lanes with positive X travel in
 * the player's direction.</p>
 */
public final class GameConfig {
    private GameConfig() {
    }

    public static final String TITLE = "Downtown Driver";
    public static final String TAGLINE = "Rush Hour Run";
    public static final String VERSION = "1.0.0";
    public static final String PREFS_NAME = "downtown-driver";

    public static final int VIRTUAL_WIDTH = 1280;
    public static final int VIRTUAL_HEIGHT = 720;

    // ---------------------------------------------------------------------
    // Road geometry / lanes
    // ---------------------------------------------------------------------
    public static final float LANE_WIDTH = 3.5f;
    public static final float ROAD_HALF_WIDTH = 7.0f; // asphalt spans x = -7 .. +7
    public static final float SIDEWALK_INNER = 7.2f;
    public static final float SIDEWALK_OUTER = 11.5f;
    public static final float BUILDING_LINE = 14.0f;
    public static final float CHUNK_LENGTH = 40.0f;

    /** Lane centres ordered from the far-left oncoming lane to the player's kerb lane. */
    public static final float[] LANE_X = {-5.25f, -1.75f, 1.75f, 5.25f};
    public static final int LANES = 4;
    public static final int ONCOMING_LANES = 2;
    public static final int PLAYER_LANE = 3;
    public static final float PLAYER_START_X = LANE_X[PLAYER_LANE];

    public static final float CHUNKS_BEHIND = 80.0f;
    public static final float CHUNKS_AHEAD = 560.0f;

    // ---------------------------------------------------------------------
    // Player car physics
    // ---------------------------------------------------------------------
    public static final float MAX_SPEED = 54.0f;            // 194.4 km/h
    public static final float REVERSE_MAX_SPEED = 9.0f;     // 32.4 km/h
    public static final float ACCEL_LOW = 13.5f;            // m/s^2 at standstill
    public static final float ACCEL_HIGH = 2.0f;            // m/s^2 near top speed
    public static final float BRAKE_DECEL = 28.0f;
    public static final float REVERSE_ACCEL = 8.0f;
    public static final float HANDBRAKE_DECEL = 24.0f;
    public static final float COAST_DECEL_BASE = 2.2f;
    public static final float COAST_DECEL_FACTOR = 0.045f;

    public static final float MAX_YAW_LOW_SPEED = 0.44f;   // ~25 degrees
    public static final float MAX_YAW_HIGH_SPEED = 0.15f;  // ~8.6 degrees
    public static final float YAW_RESPONSE = 7.5f;
    public static final float HANDBRAKE_YAW_FACTOR = 1.55f;
    public static final float CURB_SCRAPE_DECEL = 15.0f;
    public static final float CURB_IMPACT_SPEED_MULTIPLIER = 0.93f;

    /** Half extents used for collision and close-pass scoring (slightly forgiving). */
    public static final float PLAYER_HALF_WIDTH = 0.90f;
    public static final float PLAYER_HALF_LENGTH = 2.02f;
    public static final float MAX_PLAYER_X = ROAD_HALF_WIDTH - 0.92f;

    // ---------------------------------------------------------------------
    // Camera
    // ---------------------------------------------------------------------
    public static final float CAM_NEAR = 0.3f;
    public static final float CAM_FAR = 560.0f;
    public static final float CAM_BASE_FOV = 62.0f;
    public static final float CAM_MAX_FOV = 75.0f;
    public static final float CAM_BASE_DISTANCE = 9.4f;
    public static final float CAM_MAX_EXTRA_DISTANCE = 2.2f;
    public static final float CAM_BASE_HEIGHT = 4.4f;
    public static final float CAM_MAX_EXTRA_HEIGHT = 0.7f;
    public static final float CAM_MENU_FOV = 58.0f;

    // ---------------------------------------------------------------------
    // Traffic
    // ---------------------------------------------------------------------
    public static final int TRAFFIC_POOL_SIZE = 26;
    public static final int INITIAL_TRAFFIC = 20;
    public static final int MAX_TRAFFIC = 26;
    public static final float FORWARD_SPEED_MIN = 15.0f;
    public static final float FORWARD_SPEED_MAX = 25.0f;
    public static final float ONCOMING_SPEED_MIN = 19.0f;
    public static final float ONCOMING_SPEED_MAX = 28.0f;
    public static final float TRAFFIC_SPEED_PER_LEVEL = 0.9f;
    public static final float TRAFFIC_DESPAWN_BEHIND = 48.0f;
    public static final float TRAFFIC_DESPAWN_AHEAD = 475.0f;
    public static final float MIN_TRAFFIC_GAP = 28.0f;

    // ---------------------------------------------------------------------
    // Scoring
    // ---------------------------------------------------------------------
    public static final int CLOSE_OVERTAKE_POINTS = 100;
    public static final int ONCOMING_DODGE_POINTS = 250;
    public static final int DISTRICT_BONUS = 500;
    public static final float DISTRICT_LENGTH = 1000.0f;
    public static final float SPEED_SCORE_PER_SECOND = 20.0f;
    public static final float CLOSE_GAP_SAME_DIRECTION = 0.65f;
    public static final float CLOSE_GAP_ONCOMING = 0.85f;
    public static final float MIN_PASS_SPEED = 8.0f;

    public static final String[] DISTRICT_NAMES = {
        "DOWNTOWN",
        "RIVERSIDE",
        "MIDTOWN",
        "UPTOWN",
        "HARBOR",
        "SKYLINE",
        "SUNSET STRIP",
        "OLD QUARTER"
    };

    public static final String[] TRAFFIC_STYLE_NAMES = {
        "sedan_blue", "sedan_white", "compact_green", "compact_purple",
        "taxi_yellow", "van_teal", "suv_orange", "sedan_silver", "compact_coral"
    };
}

package com.downtowndriver.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.downtowndriver.gfx.Colors;

/** Fonts, rounded panel drawables and button styles for the bright arcade UI. */
public final class UiTheme implements Disposable {
    // Palette
    public static final Color NAVY = Colors.rgb(0x09162B);
    public static final Color NAVY_SOFT = Colors.rgb(0x10203C);
    public static final Color INK = Colors.rgb(0x0B1A30);
    public static final Color WHITE = Colors.rgb(0xFFFFFF);
    public static final Color CREAM = Colors.rgb(0xFFF6E6);
    public static final Color SKY = Colors.rgb(0xBFE3FF);
    public static final Color MUTED = Colors.rgb(0xB7C7DC);
    public static final Color YELLOW = Colors.rgb(0xFFC83D);
    public static final Color TEAL = Colors.rgb(0x1FC2A6);
    public static final Color ORANGE = Colors.rgb(0xFF8A3D);
    public static final Color RED = Colors.rgb(0xFF5A5F);

    public final BitmapFont fontTitle;
    public final BitmapFont fontHeading;
    public final BitmapFont fontNumber;
    public final BitmapFont fontSpeed;
    public final BitmapFont fontButton;
    public final BitmapFont fontValue;
    public final BitmapFont fontLabel;
    public final BitmapFont fontBody;
    public final BitmapFont fontSmall;

    public final Drawable panelDark;
    public final Drawable panelMenu;
    public final Drawable panelCard;
    public final Drawable panelSolid;
    public final Drawable pill;
    public final Drawable keycap;
    public final Drawable badgeYellow;
    public final Drawable barBack;
    public final Drawable barFill;
    public final Drawable toastYellow;
    public final Drawable toastTeal;
    public final Drawable toastOrange;
    public final Drawable toastInfo;

    public final TextButton.TextButtonStyle styleYellow;
    public final TextButton.TextButtonStyle styleTeal;
    public final TextButton.TextButtonStyle styleGhost;

    private final Array<Texture> textures = new Array<>();

    public UiTheme() {
        FreeTypeFontGenerator russo = new FreeTypeFontGenerator(Gdx.files.internal("fonts/RussoOne-Regular.ttf"));
        FreeTypeFontGenerator rajMedium = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Rajdhani-Medium.ttf"));
        FreeTypeFontGenerator rajSemi = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Rajdhani-SemiBold.ttf"));
        FreeTypeFontGenerator rajBold = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Rajdhani-Bold.ttf"));
        try {
            Color border = Colors.rgb(0x0A1930);
            fontTitle = generate(russo, 52, Color.WHITE, 2.8f, border, 3, Colors.rgba(0x06101F, 0.75f));
            fontHeading = generate(russo, 46, Color.WHITE, 2.6f, border, 3, Colors.rgba(0x06101F, 0.7f));
            fontNumber = generate(russo, 38, Color.WHITE, 2.0f, border, 2, Colors.rgba(0x06101F, 0.6f));
            fontSpeed = generate(russo, 66, Color.WHITE, 3.0f, border, 3, Colors.rgba(0x06101F, 0.65f));
            fontButton = generate(rajBold, 27, Color.WHITE, 0f, border, 0, Color.CLEAR);
            fontValue = generate(rajBold, 30, Color.WHITE, 0f, border, 0, Color.CLEAR);
            fontLabel = generate(rajSemi, 17, Color.WHITE, 0f, border, 0, Color.CLEAR);
            fontBody = generate(rajMedium, 20, Color.WHITE, 0f, border, 0, Color.CLEAR);
            fontSmall = generate(rajSemi, 17, Color.WHITE, 0f, border, 0, Color.CLEAR);
        } finally {
            russo.dispose();
            rajMedium.dispose();
            rajSemi.dispose();
            rajBold.dispose();
        }

        panelDark = rounded(0x0C1830, 0.80f, 0x3A5F8C, 0.90f, 22, 2.5f);
        panelMenu = rounded(0x0B172D, 0.94f, 0x40699B, 0.95f, 22, 2.5f);
        panelCard = rounded(0x0D1D38, 0.86f, 0x36577F, 0.9f, 16, 2f);
        panelSolid = rounded(0x0C1A33, 0.97f, 0x4E7FB5, 0.95f, 24, 2.5f);
        pill = rounded(0x0B1A31, 0.82f, 0x34557D, 0.9f, 18, 2f);
        keycap = rounded(0x1F3A60, 1f, 0x5A8BC2, 1f, 10, 2f);
        badgeYellow = rounded(0xFFC83D, 1f, 0xE39B00, 1f, 16, 2.5f);
        barBack = rounded(0x11213A, 0.95f, 0x2F4E76, 0.95f, 9, 1.8f);
        barFill = rounded(0xFFFFFF, 1f, 0xFFFFFF, 1f, 8, 0f);
        toastYellow = rounded(0xFFC83D, 1f, 0xFFE9A8, 1f, 18, 2.5f);
        toastTeal = rounded(0x1FC2A6, 1f, 0xA6F5E6, 1f, 18, 2.5f);
        toastOrange = rounded(0xFF8A3D, 1f, 0xFFD0A8, 1f, 18, 2.5f);
        toastInfo = rounded(0x12264A, 0.95f, 0x4E7FB5, 1f, 18, 2.5f);

        styleYellow = buttonStyle(badgeYellow, toastYellow,
            rounded(0xE0A012, 1f, 0xF8D070, 1f, 16, 2.5f), INK, INK, INK);
        styleTeal = buttonStyle(toastTeal, rounded(0x33D6BA, 1f, 0xB6F8EC, 1f, 16, 2.5f),
            rounded(0x128F79, 1f, 0x57E0C8, 1f, 16, 2.5f), INK, INK, INK);
        styleGhost = buttonStyle(rounded(0x162C4E, 0.92f, 0x41689A, 1f, 16, 2f),
            rounded(0x1F3B64, 0.96f, 0x5A88BE, 1f, 16, 2f),
            rounded(0x0E203C, 0.96f, 0x34557D, 1f, 16, 2f), CREAM, WHITE, SKY);
    }

    private static BitmapFont generate(FreeTypeFontGenerator generator, int size, Color color,
                                       float borderWidth, Color borderColor, int shadowOffset,
                                       Color shadowColor) {
        FreeTypeFontParameter p = new FreeTypeFontParameter();
        p.size = size;
        p.color = new Color(color);
        if (borderWidth > 0f) {
            p.borderWidth = borderWidth;
            p.borderColor = new Color(borderColor);
            p.borderStraight = false;
        }
        if (shadowOffset > 0) {
            p.shadowOffsetX = shadowOffset;
            p.shadowOffsetY = shadowOffset;
            p.shadowColor = new Color(shadowColor);
        }
        p.minFilter = TextureFilter.Linear;
        p.magFilter = TextureFilter.Linear;
        p.kerning = true;
        return generator.generateFont(p);
    }

    private static TextButton.TextButtonStyle buttonStyle(Drawable up, Drawable over, Drawable down,
                                                          Color fontColor, Color overColor, Color downColor) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.up = up;
        style.over = over;
        style.down = down;
        style.font = null; // filled in by caller via styleWithFont
        style.fontColor = new Color(fontColor);
        style.overFontColor = new Color(overColor);
        style.downFontColor = new Color(downColor);
        return style;
    }

    /** Clone a button style with the theme's button font attached. */
    public TextButton.TextButtonStyle withFont(TextButton.TextButtonStyle base) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle(base);
        s.font = fontButton;
        return s;
    }

    public Label.LabelStyle label(BitmapFont font, Color color) {
        return new Label.LabelStyle(font, new Color(color));
    }

    public Label.LabelStyle label(BitmapFont font, Color color, Drawable background) {
        Label.LabelStyle s = new Label.LabelStyle(font, new Color(color));
        s.background = background;
        return s;
    }

    public Drawable rounded(int fillHex, float fillAlpha, int borderHex, float borderAlpha,
                            int radius, float borderPx) {
        int size = radius * 2 + 24;
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        pm.setColor(0f, 0f, 0f, 0f);
        pm.fill();
        Color fill = Colors.rgb(fillHex);
        fill.a = fillAlpha;
        Color border = Colors.rgb(borderHex);
        border.a = borderAlpha;
        if (borderPx > 0f) {
            fillRounded(pm, 0, 0, size, size, radius, border);
            int b = Math.max(1, Math.round(borderPx));
            fillRounded(pm, b, b, size - b * 2, size - b * 2, Math.max(1, radius - b), fill);
        } else {
            fillRounded(pm, 0, 0, size, size, radius, fill);
        }
        Texture tex = new Texture(pm);
        pm.dispose();
        tex.setFilter(TextureFilter.Linear, TextureFilter.Linear);
        int split = radius + 4;
        NinePatch patch = new NinePatch(tex, split, split, split, split);
        textures.add(tex);
        return new NinePatchDrawable(patch);
    }

    private static void fillRounded(Pixmap pm, int x, int y, int w, int h, int r, Color c) {
        pm.setColor(c);
        r = Math.min(r, Math.min(w, h) / 2);
        pm.fillRectangle(x + r, y, w - r * 2, h);
        pm.fillRectangle(x, y + r, w, h - r * 2);
        pm.fillCircle(x + r, y + r, r);
        pm.fillCircle(x + w - 1 - r, y + r, r);
        pm.fillCircle(x + r, y + h - 1 - r, r);
        pm.fillCircle(x + w - 1 - r, y + h - 1 - r, r);
    }

    @Override
    public void dispose() {
        fontTitle.dispose();
        fontHeading.dispose();
        fontNumber.dispose();
        fontSpeed.dispose();
        fontButton.dispose();
        fontValue.dispose();
        fontLabel.dispose();
        fontBody.dispose();
        fontSmall.dispose();
        for (Texture t : textures) {
            t.dispose();
        }
        textures.clear();
    }
}

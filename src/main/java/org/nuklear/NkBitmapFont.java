/*
BSD 3-Clause License

Copyright (c) 2026, Night Rider

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:

1. Redistributions of source code must retain the above copyright notice, this
   list of conditions and the following disclaimer.

2. Redistributions in binary form must reproduce the above copyright notice,
   this list of conditions and the following disclaimer in the documentation
   and/or other materials provided with the distribution.

3. Neither the name of the copyright holder nor the names of its
   contributors may be used to endorse or promote products derived from
   this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
*/
package org.nuklear;

import com.jme3.font.*;

import org.lwjgl.nuklear.*;

import static org.lwjgl.system.MemoryUtil.*;

/**
 *
 * @author wil
 */
public class NkBitmapFont implements NkDestroy {

    private BitmapFont font;
    
    private NkUserFont userFont;
    
    private float size;
    private float scale = 1.0f;
    private int page;

    protected NkBitmapFont(String name) {
        this(NkGlobals.getInstance().getAssetManager().loadFont(name));
    }
    
    protected NkBitmapFont(BitmapFont font) {
        this.userFont = NkUserFont.create();
        this.font = font;
        updateSize();
        updatePage();
    }

    public NkBitmapFont size(float value) {
        this.size = value;
        return updateSize();
    }

    public NkBitmapFont page(int value) {
        this.page = value;
        return updatePage();
    }

    public float size() {
        if (size <= 0) {
            size = font.getCharSet().getLineHeight();
        }
        return size;
    }
    
    public BitmapFont font() {
        return font;
    }
    
    public NkUserFont userFont() {
        return userFont;
    }

    public static NkBitmapFont create(BitmapFont font) {
        return new NkBitmapFont(font);
    }
    
    public static NkBitmapFont create(String name) {
        return new NkBitmapFont(name);
    }
    
    private final NkTextWidthCallback textWidthCallback = NkTextWidthCallback.create((handle, h, text, len) -> {
        String str = memUTF8(text, len);
        return font.getLineWidth(str) * scale;
    });

    private final NkQueryFontGlyphCallback queryFontGlyphCallback = NkQueryFontGlyphCallback.create((handle, font_height, glyph, codepoint, next_codepoint) -> {
        BitmapCharacterSet characterSet = font.getCharSet();
        BitmapCharacter character = characterSet.getCharacter(codepoint);

        if (character != null) {
            NkUserFontGlyph ufg = NkUserFontGlyph.create(glyph);

            ufg.width(character.getWidth() * scale);
            ufg.height(character.getHeight() * scale);
            ufg.offset().set(character.getXOffset() * scale, character.getYOffset() * scale);
            ufg.xadvance(font.getCharacterAdvance((char) codepoint, (char) next_codepoint, scale));

            float u0 = (float) character.getX() / characterSet.getWidth();
            float v0 = (float) character.getY() / characterSet.getHeight();
            float u1 = u0 + (float) character.getWidth() / characterSet.getWidth();
            float v1 = v0 + (float) character.getHeight() / characterSet.getHeight();

            ufg.uv(0).set(u0, v0);
            ufg.uv(1).set(u1, v1);
        }
    });

    private NkBitmapFont updateSize() {
        scale = size() / font.getCharSet().getRenderedSize();
        userFont.width(textWidthCallback)
                .height(font.getCharSet().getLineHeight() * scale)
                .query(queryFontGlyphCallback);
        return this;
    }
    
    private NkBitmapFont updatePage() {
        NkHandle handle = userFont.texture();
        if (handle != null && handle.id() != NULL) {
            NkGlobals.getInstance().genDeleteTexture(handle.id());
        }
        userFont.texture(NkTexture.create(font.getPage(page).getTextureParam("ColorMap").getTextureValue()));
        return this;
    }

    @Override
    public void free() {
        NkGlobals.free(userFont);
        textWidthCallback.free();
        queryFontGlyphCallback.free();
    }
}

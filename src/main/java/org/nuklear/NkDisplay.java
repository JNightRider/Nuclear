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

import com.jme3.app.Application;
import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.input.InputManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.post.SceneProcessor;
import com.jme3.profile.AppProfiler;
import com.jme3.renderer.Camera;
import com.jme3.renderer.RenderManager;
import com.jme3.renderer.Renderer;
import com.jme3.renderer.ViewPort;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.system.AppSettings;
import com.jme3.texture.FrameBuffer;
import com.jme3.texture.Image;
import com.jme3.texture.Texture;
import com.jme3.texture.Texture2D;
import com.jme3.texture.image.ColorSpace;
import com.jme3.util.BufferUtils;

import org.lwjgl.nuklear.*;

import java.nio.*;
import java.util.*;

import static org.lwjgl.nuklear.Nuklear.*;
import static org.lwjgl.system.MemoryStack.*;

import static org.nuklear.NkGlobals.*;
import org.nuklear.theme.NkThemeLoader;

/**
 *
 * @author wil
 * @version 1.0.0
 * @since 2.0.0
 */
public final class NkDisplay implements SceneProcessor {
    
    private NkContext context;
    private NkUserFont defaultFont;
    
    private NkBuffer cmds;
    private NkDrawNullTexture nullTexture;
    
    private NkBitmapFont font;
    /** Input manager for nuklear. */
    private NkInputListener inputSys;
    private NkTheme theme;
    private final NkLayoutMemory layoutMemory;
    
    private Geometry drawable;
    private ViewPort viewPort;
    
    private final List<NkDrawable> drawables = new ArrayList<>();
    
    private final AssetManager assetManager;
    private final InputManager inputManager;
    private final AppSettings settings;
    private RenderManager renderManager;
    
    private int height;
    
    private boolean initialized;

    public NkDisplay(NkLayoutMemory layoutMemory, Application application) {
        this.layoutMemory = layoutMemory;
        this.assetManager = application.getAssetManager();
        this.inputManager = application.getInputManager();
        this.settings = application.getSettings();
        this.renderManager = application.getRenderManager();
        NkGlobals.getInstance().initialize(NkDisplay.this);
    }

    @Override
    public void initialize(RenderManager render, ViewPort view) {
        viewPort = view;
        renderManager = render;
        height = view.getCamera().getHeight();

        context = NkContext.create();
        defaultFont = NkUserFont.create();

        cmds = NkBuffer.create();
        nullTexture = NkDrawNullTexture.create();

        drawable = new Geometry(ANONYMOUS, new NkMesh(layoutMemory));

        setupWindow();
        setupContext();
        initialized = true;

        if (font == null) {
            font = NkBitmapFont.create("Interface/Fonts/Default.fnt")
                    .size(14)
                    .page(0);
        }
        
        applyStyleFont();
        applyStyle();
    }

    private void setupWindow() {
        nk_init(context, layoutMemory.ALLOCATOR(), null);
        context.clip()
                .copy((handle, text, len) -> {
                     System.out.println("copy()");
                })
                .paste((handle, edit) -> {
                    System.out.println("paste()");
                });

        inputSys = new NkInputListener(inputManager);
        inputManager.addRawInputListener(inputSys);

        inputSys.setContext(context);
        inputSys.setHeight((int) height);
        inputSys.reset();
    }

    private void setupContext() {
        nk_buffer_init(cmds, layoutMemory.ALLOCATOR(), layoutMemory.LAYOUT().BUFFER_INITIAL_SIZE());
        {
            Material mat = new Material(assetManager, "MatDefs/Nuklear/NkGui.j3md");
            mat.setTransparent(true);
            /*mat.setBoolean("VertexColor", true);*/
            mat.setBoolean("GammaCorrection", settings.isGammaCorrection());
            mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
            mat.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Off);
            mat.getAdditionalRenderState().setDepthTest(false);
            mat.getAdditionalRenderState().setDepthWrite(false);

            Texture2D nullTexture2D = new Texture2D(1, 1, Image.Format.RGBA8);
            ByteBuffer buffer = BufferUtils.createByteBuffer(4);
            buffer.putInt(0xFFFFFFFF).flip();

            Image image = new Image(Image.Format.BGRA8, 1, 1, buffer, ColorSpace.Linear);
            nullTexture2D.setImage(image);
            nullTexture2D.setMagFilter(Texture.MagFilter.Nearest);
            nullTexture2D.setMinFilter(Texture.MinFilter.NearestNoMipMaps);
            mat.setTexture("ColorMap", getInstance().genTextures(nullTexture2D));

            drawable.setMaterial(mat);
            drawable.setLocalScale(1f, -1f, 1f);
            drawable.setLocalTranslation(0f, height, 0f);
            drawable.updateGeometricState();
            
            renderManager.preloadScene(drawable);

            // null texture setup
            var nullTexID = image.getId();            
            nullTexture.texture().id(nullTexID);
            nullTexture.uv().set(0.5f, 0.5f);
        }
    }

    public NkDisplay styleFont(BitmapFont bitmapFont, float size) {
        return styleFont(bitmapFont, size, 0);
    }

    public NkDisplay styleFont(BitmapFont bitmapFont, float size, int page) {
        return styleFont(NkBitmapFont.create(bitmapFont)
                .size(size)
                .page(page));
    }

    public NkDisplay styleFont(NkBitmapFont font) {
        if (this.font != null) {
            free(this.font);
        }
        this.font = font;
        applyStyleFont();
        return this;
    }

    private void applyStyleFont() {
        if (initialized && font != null) {
            nk_style_set_font(context, font.userFont());
        }
    }
    
    public NkDisplay style(NkTheme theme) {
        this.theme = theme;
        applyStyle();
        return this;
    }
    
    private void applyStyle() {
        if (initialized) {
            if (theme == null || ((theme instanceof NkThemeLoader) && ((NkThemeLoader) theme).isDefault())) {
                nk_style_default(context);
            } else {
                try (var stack = stackPush()) {
                    nk_style_from_table(context, theme.load(stack));
                }
            }
        }
    }
    
    public NkDisplay newDrawable(NkDrawable drawable) {
        if (this.drawables.contains(drawable)) {
            throw new IllegalStateException("The rendering driver already exists");
        }
        this.drawables.add(drawable);
        return this;
    }
    
    public NkDrawable drawable(int index) {
        return this.drawables.get(index);
    }
    
    @SuppressWarnings("unchecked")
    public <T extends NkDrawable> T drawable(Class clazz) {
        for (var d : this.drawables) {
            if (clazz.isAssignableFrom(d.getClass())) {
                return (T) d;
            }
        }
        return null;
    }
    
    public int countDrawables() {
        return this.drawables.size();
    }
    
    @Override
    public void reshape(ViewPort viewPort, int width, int height) {
        this.inputSys.setHeight(height);
        this.height = height;
    }

    @Override
    public boolean isInitialized() {
        return initialized;
    }

    @Override
    public void preFrame(float tpf) {
        for (var d : this.drawables) {
            d.draw(context, this, tpf);
        }
    }

    @Override
    public void postQueue(RenderQueue queue) {
        Camera camera = viewPort.getCamera();
        renderManager.getRenderer().setMainFrameBufferSrgb(false);
        renderManager.setCamera(camera, true);

        render(NK_ANTI_ALIASING_ON);
        renderManager.setCamera(camera, false);
    }

    private void render(int AA) {
        try (var stack = stackPush()) {
            // fill convert configuration
            var config = NkConvertConfig.calloc(stack)
                    .vertex_layout(layoutMemory.VERTEX_LAYOUT())
                    .vertex_size(NkMesh.SIZEOF)
                    .vertex_alignment(4)
                    .tex_null(nullTexture)
                    .circle_segment_count(22)
                    .curve_segment_count(22)
                    .arc_segment_count(22)
                    .global_alpha(1.0f)
                    .shape_AA(AA)
                    .line_AA(AA);

            // setup buffers to load vertices and elements
            var vbuf = NkBuffer.malloc(stack);
            var ebuf = NkBuffer.malloc(stack);

            nk_buffer_init_fixed(vbuf, layoutMemory.vertices()/*, max_vertex_buffer*/);
            nk_buffer_init_fixed(ebuf, layoutMemory.elements()/*, max_element_buffer*/);
            nk_convert(context, cmds, vbuf, ebuf, config);
        }

        // convert from command queue into draw list and draw to screen
        NkMesh mesh = (NkMesh) drawable.getMesh();
        mesh.updateVertex();

        Material mat = drawable.getMaterial();
        Renderer renderer = renderManager.getRenderer();

        int offset = 0;
        for (var cmd = nk__draw_begin(context, cmds); cmd != null; cmd = nk__draw_next(cmd, cmds, context)) {
            if (cmd.elem_count() == 0) {
                continue;
            }

            mat.setTexture(
                    "ColorMap",
                    NkGlobals.getInstance()
                            .findTexture(cmd.texture().id())
            );
            mesh.updateElements(offset, cmd.elem_count());
            drawable.setMesh(mesh);
            drawable.setMaterial(mat);

            renderer.setClipRect(
                    (int) (cmd.clip_rect().x()),
                    (int) ((height - (int) (cmd.clip_rect().y() + cmd.clip_rect().h()))),
                    (int) (cmd.clip_rect().w()),
                    (int) (cmd.clip_rect().h())
            );
            renderManager.renderGeometry(drawable);

            offset += cmd.elem_count();
        }

        nk_clear(context);
        nk_buffer_clear(cmds);

        renderer.clearClipRect();
    }

    @Override
    public void postFrame(FrameBuffer fb) {
        
    }

    @Override
    public void cleanup() {
        inputSys.reset();
        inputManager.removeRawInputListener(inputSys);

        free(context);
        free(defaultFont);

        free(cmds);
        free(nullTexture);

        free(layoutMemory);
        initialized = false;
    }

    @Override
    public void setProfiler(AppProfiler ap) {
    
    }

    public AssetManager getAssetManager() {
        return assetManager;
    }

    public RenderManager getRenderManager() {
        return renderManager;
    }
}

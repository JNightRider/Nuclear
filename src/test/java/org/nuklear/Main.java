package org.nuklear;

import com.jme3.app.SimpleApplication;
import com.jme3.system.AppSettings;

import org.nuklear.common.Calculator;
import org.nuklear.common.Canvas;
import org.nuklear.common.Demo;

import static org.nuklear.util.NkUtil.*;

public class Main extends SimpleApplication {
    
    public static void main(String[] args) {
        Main app = new Main();
        
        AppSettings settings = new AppSettings(true);
        settings.setResolution(1024, 756);
        settings.setGammaCorrection(true);
        settings.setRenderer(AppSettings.LWJGL_OPENGL45);
        
        app.setSettings(settings);
        app.start();
    }
    
    NkDisplay display;

    @Override
    public void simpleInitApp() {
        flyCam.setEnabled(false);
        NkLayoutMemory layout = NkLayout.builder()
                .BUFFER_INITIAL_SIZE(1024 * 4)
                .build();
        
        display = new NkDisplay(layout, this);
        display.newDrawable(new Demo())
                .newDrawable(new Calculator())
                .newDrawable(new Canvas())
                
                .styleFont(assetManager.loadFont("Interface/Nuklear/Fonts/Roboto-Regular.fnt"), 13)
                .style(NkTheme.create(NkTheme.Default.THEME_RED));
        
        viewPort.addProcessor(display);
    }

    @Override
    public void simpleUpdate(float tpf) {
        Demo demo = display.drawable(Demo.class);
        viewPort.setBackgroundColor(nk_colorf_to_colorrgba(demo.background()));
    }
    
}

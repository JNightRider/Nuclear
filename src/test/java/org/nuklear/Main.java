package org.nuklear;

import com.jme3.app.SimpleApplication;
import com.jme3.scene.shape.Line;
import com.jme3.system.AppSettings;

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

    @Override
    public void simpleInitApp() {
        flyCam.setEnabled(false);
//        flyCam.setMoveSpeed(1000);
        
        
        NkLayoutMemory layout = NkLayout.builder()
                .BUFFER_INITIAL_SIZE(1024 * 4)
                .build();
        viewPort.addProcessor(new NkDisplay(layout, this));
    }
    
}

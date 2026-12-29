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

import com.jme3.asset.*;
import com.jme3.texture.*;

import java.util.function.Consumer;

import org.lwjgl.nuklear.*;

/**
 *
 * @author wil
 */
public interface NkTexture<T extends Texture> extends Consumer<NkHandle>, NkDestroy {

    @Override
    public default void accept(NkHandle handle) {
        if (handle == null) {
            throw new NullPointerException("NkHandle is null");
        }
        T texture = texture();
        if (texture == null) {
            return;
        }
        Image image = texture.getImage();
        if (image != null) {
            
            System.out.println(">> " + image.getId());
            handle.id(image.getId());
        }
    }

    T texture();
    
    public static NkTexture<Texture> create(Texture texture) {
        return new Default(texture);
    }
    
    public static NkTexture<Texture> create(String name) {
        return new Default(NkGlobals.getInstance().getAssetManager(), name);
    }
    
    static final class Default implements NkTexture<Texture> {

        private Texture texture;
        
        protected Default(AssetManager assetManager, String name) {
            this(assetManager.loadTexture(name));
        }

        protected Default(Texture texture) {
            this.texture = texture;
        }

        @Override
        public Texture texture() {
            return NkGlobals.getInstance()
                            .genTextures(texture);
        }

        @Override
        public void free() {
            NkGlobals.getInstance()
                    .genDeleteTexture(texture);
            texture = null;
        }
    }
}

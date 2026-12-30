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

import org.lwjgl.nuklear.*;

/**
 * Class responsible for managing the configuration of buffer options used by Nuklear.
 *
 * @author wil
 * @version 1.0.0
 * @since 2.0.0
 */
public final class NkLayout {

    /**
     * The size of the initial internal buffer that Nuklear will use to manage its vertices
     * 
     * @see Nuklear#nk_buffer_init(NkBuffer, NkAllocator, long)
     */
    private int bufferInitialSize = 4 * 1024;
    
    private int maxVertexBuffer = 512 * 1024;
    
    private int maxElementBuffer = 128 * 1024;

    /**
     * Create a new object of the {@link NkLayout} class to set configuration values.
     *
     * @return new {@code NkLayout}
     */
    public static NkLayout builder() { return new NkLayout(); }

    /**
     * Sets the value of {@link #bufferInitialSize}
     *
     * @param value the value
     * @return this {@code NkLayout}
     */
    public NkLayout BUFFER_INITIAL_SIZE(int value) { bufferInitialSize = value; return this; }

    /**
     * Returns the value of {@link #bufferInitialSize}
     *
     * @return the value
     */
    public int BUFFER_INITIAL_SIZE() { return bufferInitialSize; }
    
    public int MAX_VERTEX_BUFFER() { return maxVertexBuffer; }
    
    public int MAX_ELEMENT_BUFFER() { return maxElementBuffer; }
    
    public NkLayoutMemory build() {
        return new NkLayoutMemory(this);
    }
}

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

import com.jme3.scene.Mesh;
import com.jme3.scene.VertexBuffer;
import com.jme3.util.BufferUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/**
 *
 * @author wil
 */
public class NkMesh extends Mesh {
    
    public static final int SIZEOF;

    public static final int
            POSITION,
            TEXCOORD,
            COLOR;

    static {
        POSITION = 0;  // offsetof(float[2])
        TEXCOORD = 8;  // offsetof(float[2])
        COLOR    = 16; // offsetof(float[4])

        SIZEOF =  Float.BYTES * 2 // sizeof(float[2])
                + Float.BYTES * 2 // sizeof(float[2])
                + Byte.BYTES * 4; // sizeof(uint8_t[4])
    }

    private NkLayoutMemory memory;
    
    public NkMesh(NkLayoutMemory memory) {
        this.memory = memory;
        NkMesh.this.updateGeometry();
    }
    
    public void updateGeometry() {
        VertexBuffer pos = new VertexBuffer(VertexBuffer.Type.Position);
        pos.setupData(VertexBuffer.Usage.Dynamic, 2, VertexBuffer.Format.Float, memory.vertices().asFloatBuffer());
        pos.setStride(SIZEOF);
        pos.setOffset(POSITION);
        pos.updateData(null);
        pos.setNormalized(true);
        setBuffer(pos);
        
        VertexBuffer uv = new VertexBuffer(VertexBuffer.Type.TexCoord);
        uv.setupData(VertexBuffer.Usage.Dynamic, 2, VertexBuffer.Format.Float, memory.vertices().asFloatBuffer());
        uv.setStride(SIZEOF);
        uv.setOffset(TEXCOORD);
        uv.updateData(null);
        setBuffer(uv);
        
        VertexBuffer col = new VertexBuffer(VertexBuffer.Type.Color);
        col.setupData(VertexBuffer.Usage.Dynamic, 4, VertexBuffer.Format.UnsignedByte, memory.vertices());
        col.setStride(SIZEOF);
        col.setOffset(COLOR);
        col.updateData(null);
        col.setNormalized(true);
        setBuffer(col);
        
        VertexBuffer index = new VertexBuffer(VertexBuffer.Type.Index);
        index.setupData(VertexBuffer.Usage.Dynamic, 3, VertexBuffer.Format.UnsignedShort, memory.elements().asShortBuffer());
        setBuffer(index);
        
        VertexBuffer vbo = new VertexBuffer(VertexBuffer.Type.InterleavedData);
        vbo.setupData(VertexBuffer.Usage.Dynamic, 1, VertexBuffer.Format.UnsignedByte, memory.vertices());
        setBuffer(vbo);
    }
    
    public void updateVertex() {
        VertexBuffer vbo = getBuffer(VertexBuffer.Type.InterleavedData);
        ByteBuffer buffer = (ByteBuffer) vbo.getData();
        if (buffer != memory.vertices()) {
            buffer = memory.vertices(); 
        }
        vbo.updateData(buffer);
    }
    
    public void updateElements(int offset, int count) {
        VertexBuffer indx = getBuffer(VertexBuffer.Type.Index);
        ShortBuffer buffer = memory.elements().asShortBuffer();
        buffer.position(offset);
        buffer.limit(offset +  count);
        indx.updateData(buffer.slice());
    }

    @Override
    public void updateCounts() { }
}

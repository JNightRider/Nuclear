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

import com.jme3.util.BufferUtils;

import java.nio.*;

import org.lwjgl.nuklear.*;

import static org.lwjgl.nuklear.Nuklear.*;
import static org.lwjgl.system.MemoryUtil.*;

/**
 *
 * @author wil
 */
public final class NkLayoutMemory implements NkDestroy {

    private final NkLayout layout;

    private final NkAllocator allocator;

    private final NkDrawVertexLayoutElement.Buffer vertexLayout;
    
    private ByteBuffer vertices;    
    private ByteBuffer elements;

    NkLayoutMemory(NkLayout layout) {
        this.layout = layout;
        this.allocator = NkAllocator.create()
                .alloc((handle, old, size) -> nmemAllocChecked(size))
                .mfree((handle, ptr) -> nmemFree(ptr));

        this.vertexLayout = NkDrawVertexLayoutElement.create(4)
                .position(0).attribute(NK_VERTEX_POSITION).format(NK_FORMAT_FLOAT).offset(NkMesh.POSITION)
                .position(1).attribute(NK_VERTEX_TEXCOORD).format(NK_FORMAT_FLOAT).offset(NkMesh.TEXCOORD)
                .position(2).attribute(NK_VERTEX_COLOR).format(NK_FORMAT_R8G8B8A8).offset(NkMesh.COLOR)
                .position(3).attribute(NK_VERTEX_ATTRIBUTE_COUNT).format(NK_FORMAT_COUNT).offset(0)
                .flip();
    }

    public NkAllocator ALLOCATOR() { return allocator; }

    public NkDrawVertexLayoutElement.Buffer VERTEX_LAYOUT() { return vertexLayout; }

    public NkLayout LAYOUT() { return layout; }

    public ByteBuffer vertices() {
        vertices = check(vertices, layout.MAX_VERTEX_BUFFER());
        return vertices;
    }

    public ByteBuffer elements() {
        elements = check(elements, layout.MAX_ELEMENT_BUFFER());
        return elements;
    }
    
    private static ByteBuffer check(ByteBuffer value, int maxSize) {
        if (value == null) {
            return BufferUtils.createByteBuffer(maxSize);
        }
        if (value.limit() != maxSize) {
            BufferUtils.destroyDirectBuffer(value);
            return BufferUtils.createByteBuffer(maxSize);
        }
        return value;
    }

    @Override
    public void free() {
        allocator.close();
        vertexLayout.close();

        BufferUtils.destroyDirectBuffer(vertices); vertices = null;
        BufferUtils.destroyDirectBuffer(elements); elements = null;
    }
}

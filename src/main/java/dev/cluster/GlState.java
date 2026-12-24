package dev.cluster;

import org.lwjgl.opengl.GL33C;

final class GlState
{
    private final int fbo;
    private final int readFbo;
    private final int program;
    private final int vao;
    private final int arrayBuffer;
    private final int uniformBuffer;
    private final int uniformBase0;
    private final long uniformStart0;
    private final long uniformSize0;
    private final int activeTexture;
    private final int texture0;
    private final int sampler0;
    private final int[] viewport;
    private final int[] colorMask;
    private final boolean blend;
    private final boolean cull;
    private final boolean depth;
    private final boolean stencil;
    private final boolean scissor;
    private final int srcRgb;
    private final int dstRgb;
    private final int srcAlpha;
    private final int dstAlpha;
    private final int cullMode;
    private final int frontFace;
    private final int stencilMask;
    private final int stencilFunc;
    private final int stencilRef;
    private final int stencilValueMask;
    private final int unpackAlignment;
    private final int unpackRowLength;
    private final int unpackSkipPixels;
    private final int unpackSkipRows;
    
    GlState() {
        this.fbo = GL33C.glGetInteger(36006);
        this.readFbo = GL33C.glGetInteger(36010);
        this.program = GL33C.glGetInteger(35725);
        this.vao = GL33C.glGetInteger(34229);
        this.arrayBuffer = GL33C.glGetInteger(34964);
        this.uniformBuffer = GL33C.glGetInteger(35368);
        this.uniformBase0 = GL33C.glGetIntegeri(35368, 0);
        this.uniformStart0 = GL33C.glGetInteger64i(35369, 0);
        this.uniformSize0 = GL33C.glGetInteger64i(35370, 0);
        this.activeTexture = GL33C.glGetInteger(34016);
        this.viewport = new int[4];
        this.colorMask = new int[4];
        this.blend = GL33C.glIsEnabled(3042);
        this.cull = GL33C.glIsEnabled(2884);
        this.depth = GL33C.glIsEnabled(2929);
        this.stencil = GL33C.glIsEnabled(2960);
        this.scissor = GL33C.glIsEnabled(3089);
        this.srcRgb = GL33C.glGetInteger(32969);
        this.dstRgb = GL33C.glGetInteger(32968);
        this.srcAlpha = GL33C.glGetInteger(32971);
        this.dstAlpha = GL33C.glGetInteger(32970);
        this.cullMode = GL33C.glGetInteger(2885);
        this.frontFace = GL33C.glGetInteger(2886);
        this.stencilMask = GL33C.glGetInteger(2968);
        this.stencilFunc = GL33C.glGetInteger(2962);
        this.stencilRef = GL33C.glGetInteger(2967);
        this.stencilValueMask = GL33C.glGetInteger(2963);
        this.unpackAlignment = GL33C.glGetInteger(3317);
        this.unpackRowLength = GL33C.glGetInteger(3314);
        this.unpackSkipPixels = GL33C.glGetInteger(3316);
        this.unpackSkipRows = GL33C.glGetInteger(3315);
        GL33C.glGetIntegerv(2978, this.viewport);
        GL33C.glGetIntegerv(3107, this.colorMask);
        GL33C.glActiveTexture(33984);
        this.texture0 = GL33C.glGetInteger(32873);
        this.sampler0 = GL33C.glGetInteger(35097);
        GL33C.glBindSampler(0, 0);
    }
    
    void restore() {
        GL33C.glBindFramebuffer(36009, this.fbo);
        GL33C.glBindFramebuffer(36008, this.readFbo);
        GL33C.glUseProgram(this.program);
        GL33C.glBindVertexArray(this.vao);
        GL33C.glBindBuffer(34962, this.arrayBuffer);
        if (this.uniformBase0 != 0 && this.uniformSize0 > 0L) {
            GL33C.glBindBufferRange(35345, 0, this.uniformBase0, this.uniformStart0, this.uniformSize0);
        }
        else {
            GL33C.glBindBufferBase(35345, 0, this.uniformBase0);
        }
        GL33C.glBindBuffer(35345, this.uniformBuffer);
        GL33C.glActiveTexture(33984);
        GL33C.glBindTexture(3553, this.texture0);
        GL33C.glBindSampler(0, this.sampler0);
        GL33C.glActiveTexture(this.activeTexture);
        GL33C.glViewport(this.viewport[0], this.viewport[1], this.viewport[2], this.viewport[3]);
        GL33C.glColorMask(this.colorMask[0] != 0, this.colorMask[1] != 0, this.colorMask[2] != 0, this.colorMask[3] != 0);
        set(3042, this.blend);
        set(2884, this.cull);
        set(2929, this.depth);
        set(2960, this.stencil);
        set(3089, this.scissor);
        GL33C.glBlendFuncSeparate(this.srcRgb, this.dstRgb, this.srcAlpha, this.dstAlpha);
        GL33C.glCullFace(this.cullMode);
        GL33C.glFrontFace(this.frontFace);
        GL33C.glStencilMask(this.stencilMask);
        GL33C.glStencilFunc(this.stencilFunc, this.stencilRef, this.stencilValueMask);
        GL33C.glPixelStorei(3317, this.unpackAlignment);
        GL33C.glPixelStorei(3314, this.unpackRowLength);
        GL33C.glPixelStorei(3316, this.unpackSkipPixels);
        GL33C.glPixelStorei(3315, this.unpackSkipRows);
    }
    
    private static void set(final int cap, final boolean on) {
        if (on) {
            GL33C.glEnable(cap);
        }
        else {
            GL33C.glDisable(cap);
        }
    }
}

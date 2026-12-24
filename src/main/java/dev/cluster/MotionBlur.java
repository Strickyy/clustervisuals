package dev.cluster;

import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.class_276;
import org.lwjgl.opengl.GL33C;
import net.minecraft.class_10868;
import net.minecraft.class_310;

public final class MotionBlur
{
    private static final String FRAGMENT = """
                                           #version 330 core
                                           uniform sampler2D a; uniform float alpha; out vec4 o;
                                           void main(){ o=vec4(texelFetch(a,ivec2(gl_FragCoord.xy),0).rgb, alpha); }""";
    private static int program;
    private static int vao;
    private static int fbo;
    private static int history;
    private static int width;
    private static int height;
    private static long last;
    
    public static void apply() {
        final class_310 method_1551 = class_310.method_1551();
        if (!Module.MOTION_BLUR.enabled || method_1551.field_1687 == null) {
            MotionBlur.last = 0L;
            return;
        }
        final class_276 method_1552 = method_1551.method_1522();
        if (method_1552 != null) {
            final GpuTexture method_1553 = method_1552.method_30277();
            if (method_1553 instanceof final class_10868 class_10868) {
                final int method_1554 = method_1551.method_22683().method_4489();
                final int method_1555 = method_1551.method_22683().method_4506();
                final GlState glState = new GlState();
                try {
                    if (MotionBlur.program == -1) {
                        MotionBlur.program = HandOutline.program("""
                                                                 #version 330 core
                                                                 uniform sampler2D a; uniform float alpha; out vec4 o;
                                                                 void main(){ o=vec4(texelFetch(a,ivec2(gl_FragCoord.xy),0).rgb, alpha); }""");
                        MotionBlur.vao = GL33C.glGenVertexArrays();
                        MotionBlur.fbo = GL33C.glGenFramebuffers();
                    }
                    if (method_1554 != MotionBlur.width || method_1555 != MotionBlur.height) {
                        MotionBlur.width = method_1554;
                        MotionBlur.height = method_1555;
                        GL33C.glBindTexture(3553, MotionBlur.history = GL33C.glGenTextures());
                        GL33C.glTexImage2D(3553, 0, 34842, method_1554, method_1555, 0, 6408, 5126, 0L);
                        GL33C.glTexParameteri(3553, 10241, 9728);
                        GL33C.glTexParameteri(3553, 10240, 9728);
                        MotionBlur.last = 0L;
                    }
                    final long nanoTime = System.nanoTime();
                    final float n = (MotionBlur.last == 0L) ? 1.0f : ((nanoTime - MotionBlur.last) / 1.0E9f);
                    MotionBlur.last = nanoTime;
                    final float n2 = 0.06f * Module.MOTION_BLUR.get("Strength");
                    final float n3 = (n > 0.1f) ? 1.0f : (1.0f - (float)Math.exp(-n / n2));
                    GL33C.glDisable(2929);
                    GL33C.glDisable(2884);
                    GL33C.glDisable(2960);
                    GL33C.glDisable(3089);
                    GL33C.glViewport(0, 0, method_1554, method_1555);
                    GL33C.glBindVertexArray(MotionBlur.vao);
                    GL33C.glUseProgram(MotionBlur.program);
                    GL33C.glUniform1i(GL33C.glGetUniformLocation(MotionBlur.program, (CharSequence)"a"), 0);
                    final int glGetUniformLocation = GL33C.glGetUniformLocation(MotionBlur.program, (CharSequence)"alpha");
                    GL33C.glBindFramebuffer(36160, MotionBlur.fbo);
                    GL33C.glFramebufferTexture2D(36160, 36064, 3553, MotionBlur.history, 0);
                    GL33C.glColorMask(true, true, true, true);
                    GL33C.glEnable(3042);
                    GL33C.glBlendFunc(770, 771);
                    GL33C.glBindTexture(3553, class_10868.method_68427());
                    GL33C.glUniform1f(glGetUniformLocation, n3);
                    GL33C.glDrawArrays(4, 0, 3);
                    GL33C.glFramebufferTexture2D(36160, 36064, 3553, class_10868.method_68427(), 0);
                    GL33C.glColorMask(true, true, true, false);
                    GL33C.glDisable(3042);
                    GL33C.glBindTexture(3553, MotionBlur.history);
                    GL33C.glUniform1f(glGetUniformLocation, 1.0f);
                    GL33C.glDrawArrays(4, 0, 3);
                }
                finally {
                    glState.restore();
                }
            }
        }
    }
    
    static {
        MotionBlur.program = -1;
    }
}

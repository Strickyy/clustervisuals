package dev.cluster;

import java.nio.ByteBuffer;
import java.nio.Buffer;
import org.lwjgl.system.MemoryUtil;
import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.class_276;
import net.minecraft.class_10868;
import org.lwjgl.opengl.GL33C;
import net.minecraft.class_408;
import net.minecraft.class_310;

public final class HandOutline
{
    private static final String VS = "#version 330 core\nvoid main(){ vec2 p=vec2((gl_VertexID<<1)&2, gl_VertexID&2); gl_Position=vec4(p*2.0-1.0,0.0,1.0); }";
    private static final String DEPTH = """
                                        #version 330 core
                                        uniform sampler2D a; out vec4 o;
                                        void main(){ o=vec4(step(texelFetch(a,ivec2(gl_FragCoord.xy),0).r,0.99999)); }""";
    private static final String SMALL = """
                                        #version 330 core
                                        uniform sampler2D a; out vec4 o;
                                        void main(){ ivec2 p=ivec2(gl_FragCoord.xy)*8; float m=0.0; for(int x=1;x<8;x+=2) for(int y=1;y<8;y+=2) m=max(m,texelFetch(a,p+ivec2(x,y),0).r); o=vec4(m); }""";
    private static final String LINE = """
                                       #version 330 core
                                       uniform sampler2D a; uniform vec3 color; uniform float width; out vec4 o;
                                       float m(vec2 p){ return texelFetch(a,clamp(ivec2(p),ivec2(0),textureSize(a,0)-1),0).r; }
                                       void main(){ vec2 p=gl_FragCoord.xy; if(m(p)>0.5) discard; float near=0.0, far=0.0; int around=0;
                                        for(int i=0;i<16;i++){ float t=float(i)*0.3926991; vec2 d=vec2(cos(t),sin(t)); float s=m(p+d*width); around+=int(m(p+d*2.0)>0.5);
                                         near=max(near,max(s,m(p+d*width*0.5))); far=max(far,m(p+d*width*2.5)); }
                                        if(around>10) discard; float al=near>0.5?1.0:(far>0.5?0.22:0.0); if(al==0.0) discard;
                                        vec3 c=near>0.5?mix(color,vec3(1.0),0.55):color; o=vec4(c*al,al); }""";
    private static int diff;
    private static int small;
    private static int line;
    private static int vao;
    private static int fbo;
    private static int mask;
    private static int tiny;
    private static int width;
    private static int height;
    private static boolean[] cells;
    private static long readAt;
    
    private static boolean wanted(final class_310 class_310) {
        return Module.CUSTOM_HAND.enabled && class_310.field_1755 instanceof class_408;
    }
    
    private static int texture(final int n, final int n2) {
        final int glGenTextures = GL33C.glGenTextures();
        GL33C.glBindTexture(3553, glGenTextures);
        GL33C.glTexImage2D(3553, 0, 32856, n, n2, 0, 6408, 5121, 0L);
        GL33C.glTexParameteri(3553, 10241, 9728);
        GL33C.glTexParameteri(3553, 10240, 9728);
        return glGenTextures;
    }
    
    static int program(final String s) {
        final int glCreateProgram = GL33C.glCreateProgram();
        final int[] array = { GL33C.glCreateShader(35633), GL33C.glCreateShader(35632) };
        final String[] array2 = { "#version 330 core\nvoid main(){ vec2 p=vec2((gl_VertexID<<1)&2, gl_VertexID&2); gl_Position=vec4(p*2.0-1.0,0.0,1.0); }", s };
        for (int i = 0; i < 2; ++i) {
            GL33C.glShaderSource(array[i], (CharSequence)array2[i]);
            GL33C.glCompileShader(array[i]);
            if (GL33C.glGetShaderi(array[i], 35713) == 0) {
                System.err.println("[Cluster] outline shader: " + GL33C.glGetShaderInfoLog(array[i]));
            }
            GL33C.glAttachShader(glCreateProgram, array[i]);
        }
        GL33C.glLinkProgram(glCreateProgram);
        return glCreateProgram;
    }
    
    private static void prepare(final int width, final int height) {
        if (HandOutline.diff == -1) {
            HandOutline.diff = program("""
                                       #version 330 core
                                       uniform sampler2D a; out vec4 o;
                                       void main(){ o=vec4(step(texelFetch(a,ivec2(gl_FragCoord.xy),0).r,0.99999)); }""");
            HandOutline.small = program("""
                                        #version 330 core
                                        uniform sampler2D a; out vec4 o;
                                        void main(){ ivec2 p=ivec2(gl_FragCoord.xy)*8; float m=0.0; for(int x=1;x<8;x+=2) for(int y=1;y<8;y+=2) m=max(m,texelFetch(a,p+ivec2(x,y),0).r); o=vec4(m); }""");
            HandOutline.line = program("""
                                       #version 330 core
                                       uniform sampler2D a; uniform vec3 color; uniform float width; out vec4 o;
                                       float m(vec2 p){ return texelFetch(a,clamp(ivec2(p),ivec2(0),textureSize(a,0)-1),0).r; }
                                       void main(){ vec2 p=gl_FragCoord.xy; if(m(p)>0.5) discard; float near=0.0, far=0.0; int around=0;
                                        for(int i=0;i<16;i++){ float t=float(i)*0.3926991; vec2 d=vec2(cos(t),sin(t)); float s=m(p+d*width); around+=int(m(p+d*2.0)>0.5);
                                         near=max(near,max(s,m(p+d*width*0.5))); far=max(far,m(p+d*width*2.5)); }
                                        if(around>10) discard; float al=near>0.5?1.0:(far>0.5?0.22:0.0); if(al==0.0) discard;
                                        vec3 c=near>0.5?mix(color,vec3(1.0),0.55):color; o=vec4(c*al,al); }""");
            HandOutline.vao = GL33C.glGenVertexArrays();
            HandOutline.fbo = GL33C.glGenFramebuffers();
        }
        if (width != HandOutline.width || height != HandOutline.height) {
            HandOutline.width = width;
            HandOutline.height = height;
            HandOutline.mask = texture(width, height);
            HandOutline.tiny = texture(width / 8, height / 8);
            HandOutline.cells = null;
            HandOutline.readAt = 0L;
        }
    }
    
    private static void pass(final int n, final int n2, final int n3, final int n4) {
        GL33C.glBindFramebuffer(36160, HandOutline.fbo);
        GL33C.glFramebufferTexture2D(36160, 36064, 3553, n2, 0);
        GL33C.glViewport(0, 0, n3, n4);
        GL33C.glUseProgram(n);
        GL33C.glDrawArrays(4, 0, 3);
    }
    
    public static void finish() {
        final class_310 method_1551 = class_310.method_1551();
        if (!wanted(method_1551)) {
            HandOutline.cells = null;
            HandOutline.readAt = 0L;
            return;
        }
        final class_276 method_1552 = method_1551.method_1522();
        if (method_1552 != null) {
            final GpuTexture method_1553 = method_1552.method_30277();
            if (method_1553 instanceof final class_10868 class_10868) {
                final GpuTexture method_1554 = method_1552.method_30278();
                if (method_1554 instanceof final class_10868 class_10869) {
                    final GlState glState = new GlState();
                    try {
                        prepare(method_1551.method_22683().method_4489(), method_1551.method_22683().method_4506());
                        GL33C.glDisable(3042);
                        GL33C.glDisable(2929);
                        GL33C.glDisable(2884);
                        GL33C.glDisable(2960);
                        GL33C.glDisable(3089);
                        GL33C.glColorMask(true, true, true, true);
                        GL33C.glBindVertexArray(HandOutline.vao);
                        GL33C.glBindTexture(3553, class_10869.method_68427());
                        GL33C.glUseProgram(HandOutline.diff);
                        GL33C.glUniform1i(GL33C.glGetUniformLocation(HandOutline.diff, (CharSequence)"a"), 0);
                        pass(HandOutline.diff, HandOutline.mask, HandOutline.width, HandOutline.height);
                        GL33C.glBindTexture(3553, HandOutline.mask);
                        GL33C.glUseProgram(HandOutline.small);
                        GL33C.glUniform1i(GL33C.glGetUniformLocation(HandOutline.small, (CharSequence)"a"), 0);
                        pass(HandOutline.small, HandOutline.tiny, HandOutline.width / 8, HandOutline.height / 8);
                        if (System.currentTimeMillis() - HandOutline.readAt > 50L) {
                            HandOutline.readAt = System.currentTimeMillis();
                            read(HandOutline.width / 8, HandOutline.height / 8);
                        }
                        if (HandOutline.cells != null) {
                            final int accent = Theme.accent();
                            GL33C.glEnable(3042);
                            GL33C.glBlendFunc(1, 771);
                            GL33C.glUseProgram(HandOutline.line);
                            GL33C.glUniform1i(GL33C.glGetUniformLocation(HandOutline.line, (CharSequence)"a"), 0);
                            GL33C.glUniform3f(GL33C.glGetUniformLocation(HandOutline.line, (CharSequence)"color"), (accent >> 16 & 0xFF) / 255.0f, (accent >> 8 & 0xFF) / 255.0f, (accent & 0xFF) / 255.0f);
                            GL33C.glUniform1f(GL33C.glGetUniformLocation(HandOutline.line, (CharSequence)"width"), Math.max(2.0f, HandOutline.height / 360.0f));
                            pass(HandOutline.line, class_10868.method_68427(), HandOutline.width, HandOutline.height);
                        }
                    }
                    finally {
                        glState.restore();
                    }
                }
            }
        }
    }
    
    private static void read(final int n, final int n2) {
        final int glGetInteger = GL33C.glGetInteger(35053);
        final int glGetInteger2 = GL33C.glGetInteger(3333);
        final ByteBuffer memAlloc = MemoryUtil.memAlloc(n * n2 * 4);
        try {
            GL33C.glBindBuffer(35051, 0);
            GL33C.glPixelStorei(3333, 4);
            GL33C.glReadPixels(0, 0, n, n2, 6408, 5121, memAlloc);
            final boolean[] array = new boolean[n * n2];
            int n3 = 0;
            for (int i = 0; i < n * n2; ++i) {
                array[i] = (memAlloc.get(i * 4) != 0);
                n3 += (array[i] ? 1 : 0);
            }
            HandOutline.cells = (boolean[])((n3 > 3 && n3 < n * n2 * 0.3) ? array : null);
        }
        finally {
            MemoryUtil.memFree((Buffer)memAlloc);
            GL33C.glBindBuffer(35051, glGetInteger);
            GL33C.glPixelStorei(3333, glGetInteger2);
        }
    }
    
    static boolean ready() {
        return HandOutline.cells != null;
    }
    
    static boolean hit(final float n, final float n2) {
        if (HandOutline.cells == null) {
            return false;
        }
        final int n3 = HandOutline.width / 8;
        final int n4 = HandOutline.height / 8;
        final int n5 = (int)(n / 8.0f);
        final int n6 = (int)((HandOutline.height - n2) / 8.0f);
        for (int i = Math.max(0, n5 - 2); i <= Math.min(n3 - 1, n5 + 2); ++i) {
            for (int j = Math.max(0, n6 - 2); j <= Math.min(n4 - 1, n6 + 2); ++j) {
                if (HandOutline.cells[j * n3 + i]) {
                    return true;
                }
            }
        }
        return false;
    }
    
    static {
        HandOutline.diff = -1;
    }
}

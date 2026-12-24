package dev.cluster;

import org.lwjgl.opengl.GL33C;

final class PostFx
{
    private static final String VERTEX = """
                                         #version 330 core
                                         out vec2 uv;
                                         void main() {
                                             uv = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
                                             gl_Position = vec4(uv * 2.0 - 1.0, 0.0, 1.0);
                                         }
                                         """;
    private static final String FRAGMENT = """
                                           #version 330 core
                                           in vec2 uv;
                                           out vec4 color;
                                           uniform sampler2D frame;
                                           uniform float saturation;
                                           void main() {
                                               vec3 c = texture(frame, uv).rgb;
                                               float gray = dot(c, vec3(0.299, 0.587, 0.114));
                                               c = mix(vec3(gray), c, saturation);
                                               color = vec4(c, 1.0);
                                           }
                                           """;
    private static int program;
    private static int vao;
    private static int texture;
    
    private static int shader(final int type, final String source) {
        final int id = GL33C.glCreateShader(type);
        GL33C.glShaderSource(id, (CharSequence)source);
        GL33C.glCompileShader(id);
        if (GL33C.glGetShaderi(id, 35713) == 0) {
            System.err.println("[Cluster] shader: " + GL33C.glGetShaderInfoLog(id));
        }
        return id;
    }
    
    private static void init() {
        PostFx.program = GL33C.glCreateProgram();
        final int vs = shader(35633, """
                                     #version 330 core
                                     out vec2 uv;
                                     void main() {
                                         uv = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
                                         gl_Position = vec4(uv * 2.0 - 1.0, 0.0, 1.0);
                                     }
                                     """);
        final int fs = shader(35632, """
                                     #version 330 core
                                     in vec2 uv;
                                     out vec4 color;
                                     uniform sampler2D frame;
                                     uniform float saturation;
                                     void main() {
                                         vec3 c = texture(frame, uv).rgb;
                                         float gray = dot(c, vec3(0.299, 0.587, 0.114));
                                         c = mix(vec3(gray), c, saturation);
                                         color = vec4(c, 1.0);
                                     }
                                     """);
        GL33C.glAttachShader(PostFx.program, vs);
        GL33C.glAttachShader(PostFx.program, fs);
        GL33C.glLinkProgram(PostFx.program);
        GL33C.glDeleteShader(vs);
        GL33C.glDeleteShader(fs);
        PostFx.vao = GL33C.glGenVertexArrays();
        PostFx.texture = GL33C.glGenTextures();
    }
    
    static void apply(final int w, final int h) {
        if (PostFx.program == -1) {
            init();
        }
        final Module m = Module.CUSTOM_WORLD;
        GL33C.glBindFramebuffer(36008, 0);
        GL33C.glActiveTexture(33984);
        GL33C.glBindTexture(3553, PostFx.texture);
        GL33C.glTexParameteri(3553, 10241, 9728);
        GL33C.glTexParameteri(3553, 10240, 9728);
        GL33C.glCopyTexImage2D(3553, 0, 32849, 0, 0, w, h, 0);
        GL33C.glDisable(3042);
        GL33C.glDisable(2929);
        GL33C.glDisable(2884);
        GL33C.glDisable(2960);
        GL33C.glUseProgram(PostFx.program);
        GL33C.glUniform1i(GL33C.glGetUniformLocation(PostFx.program, (CharSequence)"frame"), 0);
        GL33C.glUniform1f(GL33C.glGetUniformLocation(PostFx.program, (CharSequence)"saturation"), m.get("Saturation"));
        GL33C.glBindVertexArray(PostFx.vao);
        GL33C.glDrawArrays(4, 0, 3);
    }
    
    static {
        PostFx.program = -1;
    }
}

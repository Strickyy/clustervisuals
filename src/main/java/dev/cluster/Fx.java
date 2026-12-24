package dev.cluster;

import java.nio.FloatBuffer;
import java.nio.Buffer;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.opengl.GL33C;
import java.util.Arrays;

final class Fx
{
    private static final int ORB = 0;
    private static final int STAR = 1;
    private static final int HEART = 2;
    private static final int LINE = 3;
    private static final int BOX = 4;
    private static final int SHADOW = 5;
    private static final int FLAT = 6;
    private static final int STRIDE = 13;
    private static final String VERTEX = """
                                         #version 330 core
                                         layout(location = 0) in vec2 pos;
                                         layout(location = 1) in vec4 shapeIn;
                                         layout(location = 2) in vec3 extraIn;
                                         layout(location = 3) in vec4 colorIn;
                                         uniform vec2 screen;
                                         out vec2 local;
                                         out vec2 size;
                                         out vec3 extra;
                                         out vec4 tint;
                                         void main() {
                                             local = shapeIn.xy;
                                             size = shapeIn.zw;
                                             extra = extraIn;
                                             tint = colorIn;
                                             gl_Position = vec4(pos.x / screen.x * 2.0 - 1.0, 1.0 - pos.y / screen.y * 2.0, 0.0, 1.0);
                                         }
                                         """;
    private static final String FRAGMENT = """
                                           #version 330 core
                                           in vec2 local;
                                           in vec2 size;
                                           in vec3 extra;
                                           in vec4 tint;
                                           out vec4 result;
                                           
                                           float box(vec2 p, vec2 half_, float r) {
                                               vec2 q = abs(p) - half_ + r;
                                               return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
                                           }
                                           
                                           float heart(vec2 p) {
                                               p.x = abs(p.x);
                                               if (p.y + p.x > 1.0) return length(p - vec2(0.25, 0.75)) - 0.3536;
                                               vec2 a = p - vec2(0.0, 1.0);
                                               vec2 b = p - 0.5 * max(p.x + p.y, 0.0);
                                               return sqrt(min(dot(a, a), dot(b, b))) * sign(p.x - p.y);
                                           }
                                           
                                           void main() {
                                               float radius = extra.x, param = extra.y;
                                               int type = int(extra.z + 0.5);
                                               vec3 rgb = tint.rgb;
                                               float a = 0.0, additive = 0.0;
                                               if (type == 0) {
                                                   float d = length(local) / size.x;
                                                   float core = 1.0 - smoothstep(0.22, 0.38, d);
                                                   a = core + 0.55 * exp(-d * d * 5.0) * max(0.0, 1.0 - d * d);
                                                   rgb = mix(rgb, vec3(1.0), core * 0.6);
                                                   additive = 0.7;
                                               } else if (type == 1) {
                                                   vec2 p = abs(local) / size.x;
                                                   float rays = max(0.0, 1.0 - (sqrt(p.x) + sqrt(p.y)));
                                                   float glow = exp(-dot(p, p) * 9.0);
                                                   a = smoothstep(0.0, 0.25, rays) + 0.45 * glow;
                                                   rgb = mix(rgb, vec3(1.0), smoothstep(0.2, 0.6, rays));
                                                   additive = 0.7;
                                               } else if (type == 2) {
                                                   vec2 p = vec2(local.x, -local.y) / size.x * 0.95 + vec2(0.0, 0.55);
                                                   float d = heart(p);
                                                   a = (1.0 - smoothstep(-0.03, 0.04, d)) + 0.35 * exp(-max(d, 0.0) * 9.0);
                                                   additive = 0.35;
                                               } else if (type == 3) {
                                                   vec2 p = vec2(max(abs(local.x) - size.x, 0.0), local.y);
                                                   float d = length(p);
                                                   float core = 1.0 - smoothstep(size.y - 0.7, size.y + 0.7, d);
                                                   float glow = exp(-d * d / (size.y * size.y * 6.0));
                                                   a = core + 0.45 * glow;
                                                   rgb = mix(rgb, vec3(1.0), core * 0.25);
                                                   // \u0441\u0442\u044b\u043a\u0438 \u043a\u043e\u043b\u0435\u0446 \u0431\u0435\u0437 \u043d\u0430\u043b\u043e\u0436\u0435\u043d\u0438\u044f, \u0447\u0442\u043e\u0431\u044b \u043d\u0435 \u0431\u044b\u043b\u043e «\u0431\u0443\u0441\u0438\u043d»
                                                   if (param > 0.0) a *= 1.0 - smoothstep(-0.6, 0.6, abs(local.x) - size.x - 0.4);
                                                   additive = 0.5;
                                               } else if (type == 4) {
                                                   float d = box(local, size, radius);
                                                   if (param > 0.0) d = abs(d + param * 0.5) - param * 0.5;
                                                   a = 1.0 - smoothstep(-0.7, 0.7, d);
                                               } else if (type == 5) {
                                                   float d = box(local, size, radius);
                                                   float t = clamp(1.0 - d / param, 0.0, 1.0);
                                                   a = t * t * smoothstep(-1.0, 1.0, d);
                                               } else {
                                                   a = 1.0;
                                               }
                                               a = clamp(a, 0.0, 1.0) * tint.a;
                                               result = vec4(rgb * a, a * (1.0 - additive));
                                           }
                                           """;
    private static float[] data;
    private static int count;
    private static int program;
    private static int vao;
    private static int vbo;
    private static int screenLocation;
    static float offsetX;
    static float offsetY;
    static float scale;
    static float opacity;
    
    static void transform(final float offsetX, final float offsetY, final float scale, final float opacity) {
        Fx.offsetX = offsetX;
        Fx.offsetY = offsetY;
        Fx.scale = scale;
        Fx.opacity = opacity;
    }
    
    static void reset() {
        transform(0.0f, 0.0f, 1.0f, 1.0f);
    }
    
    private static void vertex(final float n, final float n2, final float n3, final float n4, final float n5, final float n6, final float n7, final float n8, final int n9, final int n10) {
        if (Fx.count + 13 > Fx.data.length) {
            Fx.data = Arrays.copyOf(Fx.data, Fx.data.length * 2);
        }
        Fx.data[Fx.count++] = Fx.offsetX + n * Fx.scale;
        Fx.data[Fx.count++] = Fx.offsetY + n2 * Fx.scale;
        Fx.data[Fx.count++] = n3 * Fx.scale;
        Fx.data[Fx.count++] = n4 * Fx.scale;
        Fx.data[Fx.count++] = n5 * Fx.scale;
        Fx.data[Fx.count++] = n6 * Fx.scale;
        Fx.data[Fx.count++] = n7 * Fx.scale;
        Fx.data[Fx.count++] = n8 * Fx.scale;
        Fx.data[Fx.count++] = (float)n9;
        Fx.data[Fx.count++] = (n10 >> 16 & 0xFF) / 255.0f;
        Fx.data[Fx.count++] = (n10 >> 8 & 0xFF) / 255.0f;
        Fx.data[Fx.count++] = (n10 & 0xFF) / 255.0f;
        Fx.data[Fx.count++] = (n10 >>> 24) / 255.0f * Fx.opacity;
    }
    
    private static void quad(final float n, final float n2, final float n3, final float n4, final float n5, final double n6, final float n7, final float n8, final int n9, final int n10, final int n11) {
        final float n12 = (float)Math.cos(n6);
        final float n13 = (float)Math.sin(n6);
        final float n14 = n3 + n5;
        final float n15 = n4 + n5;
        final float[][] array = { { -n14, -n15 }, { n14, -n15 }, { n14, n15 }, { -n14, n15 } };
        for (final int n16 : new int[] { 0, 1, 2, 0, 2, 3 }) {
            final float n17 = array[n16][0];
            final float n18 = array[n16][1];
            vertex(n + n17 * n12 - n18 * n13, n2 + n17 * n13 + n18 * n12, n17, n18, n3, n4, n7, n8, n9, (n18 < 0.0f) ? n10 : n11);
        }
    }
    
    static void orb(final float n, final float n2, final float n3, final int n4) {
        quad(n, n2, n3 * 2.6f, n3 * 2.6f, 0.0f, 0.0, 0.0f, 0.0f, 0, n4, n4);
    }
    
    static void star(final float n, final float n2, final float n3, final double n4, final int n5) {
        quad(n, n2, n3 * 2.4f, n3 * 2.4f, 0.0f, n4, 0.0f, 0.0f, 1, n5, n5);
    }
    
    static void heart(final float n, final float n2, final float n3, final int n4) {
        quad(n, n2, n3 * 1.6f, n3 * 1.6f, n3, 0.0, 0.0f, 0.0f, 2, n4, n4);
    }
    
    static void line(final float n, final float n2, final float n3, final float n4, final float n5, final int n6) {
        segment(n, n2, n3, n4, n5, 0.0f, n6);
    }
    
    static void arc(final float n, final float n2, final float n3, final float n4, final float n5, final int n6) {
        segment(n, n2, n3, n4, n5, 1.0f, n6);
    }
    
    private static void segment(final float n, final float n2, final float n3, final float n4, final float n5, final float n6, final int n7) {
        final float n8 = n3 - n;
        final float n9 = n4 - n2;
        final float n10 = (float)Math.sqrt(n8 * n8 + n9 * n9);
        final float n11 = n5 / 2.0f;
        quad((n + n3) / 2.0f, (n2 + n4) / 2.0f, n10 / 2.0f, n11, n11 * 4.0f, Math.atan2(n9, n8), 0.0f, n6, 3, n7, n7);
    }
    
    static void box(final float n, final float n2, final float a, final float b, final float a2, final int n3, final int n4) {
        quad(n + a / 2.0f, n2 + b / 2.0f, a / 2.0f, b / 2.0f, 1.0f, 0.0, Math.min(a2, Math.min(a, b) / 2.0f), 0.0f, 4, n3, n4);
    }
    
    static void box(final float n, final float n2, final float n3, final float n4, final float n5, final int n6) {
        box(n, n2, n3, n4, n5, n6, n6);
    }
    
    static void outline(final float n, final float n2, final float a, final float b, final float a2, final float n3, final int n4) {
        quad(n + a / 2.0f, n2 + b / 2.0f, a / 2.0f, b / 2.0f, 1.0f, 0.0, Math.min(a2, Math.min(a, b) / 2.0f), n3, 4, n4, n4);
    }
    
    static void frame(final float n, final float n2, final float n3, final double n4, final float n5, final int n6) {
        quad(n, n2, n3, n3, 1.0f, n4, n3 * 0.45f, n5, 4, n6, n6);
    }
    
    static void shadow(final float n, final float n2, final float a, final float b, final float a2, final float n3, final int n4) {
        if (Module.THEME.get("Glow") != 1.0f) {
            quad(n + a / 2.0f, n2 + b / 2.0f, a / 2.0f, b / 2.0f, n3, 0.0, Math.min(a2, Math.min(a, b) / 2.0f), n3, 5, n4, n4);
        }
    }
    
    static void circle(final float n, final float n2, final float n3, final int n4) {
        box(n - n3, n2 - n3, n3 * 2.0f, n3 * 2.0f, n3, n4);
    }
    
    private static void flat(final float n, final float n2, final int n3) {
        vertex(n, n2, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 6, n3);
    }
    
    static void ribbon(final float[][] array, final int[] array2, final boolean b) {
        final int length = array.length;
        final float[][] array3 = new float[length][];
        final int[][] array4 = new int[length][];
        for (int i = 0; i < length; ++i) {
            if (array[i] != null) {
                float[] array5 = array[b ? ((i + length - 1) % length) : Math.max(0, i - 1)];
                float[] array6 = array[b ? ((i + 1) % length) : Math.min(length - 1, i + 1)];
                if (array5 == null) {
                    array5 = array[i];
                }
                if (array6 == null) {
                    array6 = array[i];
                }
                final float n = array6[0] - array5[0];
                final float n2 = array6[1] - array5[1];
                final float n3 = (float)Math.max(0.001, Math.sqrt(n * n + n2 * n2));
                final float n4 = -n2 / n3;
                final float n5 = n / n3;
                final float max = Math.max(0.8f, array[i][2] / 2.0f);
                final float[] array7 = { -max * 3.0f, -max - 0.8f, -max + 0.6f, max - 0.6f, max + 0.8f, max * 3.0f };
                array3[i] = new float[12];
                for (int j = 0; j < 6; ++j) {
                    array3[i][j * 2] = array[i][0] + n4 * array7[j];
                    array3[i][j * 2 + 1] = array[i][1] + n5 * array7[j];
                }
                final int n6 = array2[i];
                final int n7 = n6 >> 16 & 0xFF;
                final int n8 = n6 >> 8 & 0xFF;
                final int n9 = n6 & 0xFF;
                final int n10 = (n6 & 0xFF000000) | n7 + (255 - n7) / 3 << 16 | n8 + (255 - n8) / 3 << 8 | n9 + (255 - n9) / 3;
                array4[i] = new int[] { Draw.alpha(n6, 0.0f), Draw.alpha(n6, 0.32f), n10, n10, Draw.alpha(n6, 0.32f), Draw.alpha(n6, 0.0f) };
            }
        }
        for (int k = 0; k < (b ? length : (length - 1)); ++k) {
            final int n11 = (k + 1) % length;
            if (array3[k] != null) {
                if (array3[n11] != null) {
                    for (int l = 0; l < 5; ++l) {
                        final float[] array8 = array3[k];
                        final float[] array9 = array3[n11];
                        flat(array8[l * 2], array8[l * 2 + 1], array4[k][l]);
                        flat(array8[l * 2 + 2], array8[l * 2 + 3], array4[k][l + 1]);
                        flat(array9[l * 2 + 2], array9[l * 2 + 3], array4[n11][l + 1]);
                        flat(array8[l * 2], array8[l * 2 + 1], array4[k][l]);
                        flat(array9[l * 2 + 2], array9[l * 2 + 3], array4[n11][l + 1]);
                        flat(array9[l * 2], array9[l * 2 + 1], array4[n11][l]);
                    }
                }
            }
        }
    }
    
    static void quad4(final float[] array, final float[] array2, final float[] array3, final float[] array4, final int n, final int n2) {
        flat(array[0], array[1], n);
        flat(array2[0], array2[1], n);
        flat(array3[0], array3[1], n2);
        flat(array[0], array[1], n);
        flat(array3[0], array3[1], n2);
        flat(array4[0], array4[1], n2);
    }
    
    static void triangle(final float[] array, final float[] array2, final float[] array3, final int n, final int n2) {
        vertex(array[0], array[1], 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 6, n);
        vertex(array2[0], array2[1], 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 6, n2);
        vertex(array3[0], array3[1], 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 6, n2);
    }
    
    private static int shader(final int n, final String s) {
        final int glCreateShader = GL33C.glCreateShader(n);
        GL33C.glShaderSource(glCreateShader, (CharSequence)s);
        GL33C.glCompileShader(glCreateShader);
        if (GL33C.glGetShaderi(glCreateShader, 35713) == 0) {
            System.err.println("[Cluster] shader: " + GL33C.glGetShaderInfoLog(glCreateShader));
        }
        return glCreateShader;
    }
    
    private static void init() {
        Fx.program = GL33C.glCreateProgram();
        final int shader = shader(35633, """
                                         #version 330 core
                                         layout(location = 0) in vec2 pos;
                                         layout(location = 1) in vec4 shapeIn;
                                         layout(location = 2) in vec3 extraIn;
                                         layout(location = 3) in vec4 colorIn;
                                         uniform vec2 screen;
                                         out vec2 local;
                                         out vec2 size;
                                         out vec3 extra;
                                         out vec4 tint;
                                         void main() {
                                             local = shapeIn.xy;
                                             size = shapeIn.zw;
                                             extra = extraIn;
                                             tint = colorIn;
                                             gl_Position = vec4(pos.x / screen.x * 2.0 - 1.0, 1.0 - pos.y / screen.y * 2.0, 0.0, 1.0);
                                         }
                                         """);
        final int shader2 = shader(35632, """
                                          #version 330 core
                                          in vec2 local;
                                          in vec2 size;
                                          in vec3 extra;
                                          in vec4 tint;
                                          out vec4 result;
                                          
                                          float box(vec2 p, vec2 half_, float r) {
                                              vec2 q = abs(p) - half_ + r;
                                              return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
                                          }
                                          
                                          float heart(vec2 p) {
                                              p.x = abs(p.x);
                                              if (p.y + p.x > 1.0) return length(p - vec2(0.25, 0.75)) - 0.3536;
                                              vec2 a = p - vec2(0.0, 1.0);
                                              vec2 b = p - 0.5 * max(p.x + p.y, 0.0);
                                              return sqrt(min(dot(a, a), dot(b, b))) * sign(p.x - p.y);
                                          }
                                          
                                          void main() {
                                              float radius = extra.x, param = extra.y;
                                              int type = int(extra.z + 0.5);
                                              vec3 rgb = tint.rgb;
                                              float a = 0.0, additive = 0.0;
                                              if (type == 0) {
                                                  float d = length(local) / size.x;
                                                  float core = 1.0 - smoothstep(0.22, 0.38, d);
                                                  a = core + 0.55 * exp(-d * d * 5.0) * max(0.0, 1.0 - d * d);
                                                  rgb = mix(rgb, vec3(1.0), core * 0.6);
                                                  additive = 0.7;
                                              } else if (type == 1) {
                                                  vec2 p = abs(local) / size.x;
                                                  float rays = max(0.0, 1.0 - (sqrt(p.x) + sqrt(p.y)));
                                                  float glow = exp(-dot(p, p) * 9.0);
                                                  a = smoothstep(0.0, 0.25, rays) + 0.45 * glow;
                                                  rgb = mix(rgb, vec3(1.0), smoothstep(0.2, 0.6, rays));
                                                  additive = 0.7;
                                              } else if (type == 2) {
                                                  vec2 p = vec2(local.x, -local.y) / size.x * 0.95 + vec2(0.0, 0.55);
                                                  float d = heart(p);
                                                  a = (1.0 - smoothstep(-0.03, 0.04, d)) + 0.35 * exp(-max(d, 0.0) * 9.0);
                                                  additive = 0.35;
                                              } else if (type == 3) {
                                                  vec2 p = vec2(max(abs(local.x) - size.x, 0.0), local.y);
                                                  float d = length(p);
                                                  float core = 1.0 - smoothstep(size.y - 0.7, size.y + 0.7, d);
                                                  float glow = exp(-d * d / (size.y * size.y * 6.0));
                                                  a = core + 0.45 * glow;
                                                  rgb = mix(rgb, vec3(1.0), core * 0.25);
                                                  // \u0441\u0442\u044b\u043a\u0438 \u043a\u043e\u043b\u0435\u0446 \u0431\u0435\u0437 \u043d\u0430\u043b\u043e\u0436\u0435\u043d\u0438\u044f, \u0447\u0442\u043e\u0431\u044b \u043d\u0435 \u0431\u044b\u043b\u043e «\u0431\u0443\u0441\u0438\u043d»
                                                  if (param > 0.0) a *= 1.0 - smoothstep(-0.6, 0.6, abs(local.x) - size.x - 0.4);
                                                  additive = 0.5;
                                              } else if (type == 4) {
                                                  float d = box(local, size, radius);
                                                  if (param > 0.0) d = abs(d + param * 0.5) - param * 0.5;
                                                  a = 1.0 - smoothstep(-0.7, 0.7, d);
                                              } else if (type == 5) {
                                                  float d = box(local, size, radius);
                                                  float t = clamp(1.0 - d / param, 0.0, 1.0);
                                                  a = t * t * smoothstep(-1.0, 1.0, d);
                                              } else {
                                                  a = 1.0;
                                              }
                                              a = clamp(a, 0.0, 1.0) * tint.a;
                                              result = vec4(rgb * a, a * (1.0 - additive));
                                          }
                                          """);
        GL33C.glAttachShader(Fx.program, shader);
        GL33C.glAttachShader(Fx.program, shader2);
        GL33C.glLinkProgram(Fx.program);
        GL33C.glDeleteShader(shader);
        GL33C.glDeleteShader(shader2);
        Fx.screenLocation = GL33C.glGetUniformLocation(Fx.program, (CharSequence)"screen");
        Fx.vao = GL33C.glGenVertexArrays();
        Fx.vbo = GL33C.glGenBuffers();
        GL33C.glBindVertexArray(Fx.vao);
        GL33C.glBindBuffer(34962, Fx.vbo);
        final int n = 52;
        final int[] array = { 2, 4, 3, 4 };
        long n2 = 0L;
        for (int i = 0; i < array.length; ++i) {
            GL33C.glEnableVertexAttribArray(i);
            GL33C.glVertexAttribPointer(i, array[i], 5126, false, n, n2);
            n2 += array[i] * 4L;
        }
    }
    
    static void flush(final int n, final int n2) {
        if (Fx.count != 0) {
            if (Fx.program == -1) {
                init();
            }
            GL33C.glEnable(3042);
            GL33C.glBlendFunc(1, 771);
            GL33C.glDisable(2929);
            GL33C.glDisable(2884);
            GL33C.glDisable(2960);
            GL33C.glUseProgram(Fx.program);
            GL33C.glUniform2f(Fx.screenLocation, (float)n, (float)n2);
            GL33C.glBindVertexArray(Fx.vao);
            GL33C.glBindBuffer(34962, Fx.vbo);
            final FloatBuffer memAllocFloat = MemoryUtil.memAllocFloat(Fx.count);
            try {
                memAllocFloat.put(Fx.data, 0, Fx.count).flip();
                GL33C.glBufferData(34962, memAllocFloat, 35040);
            }
            finally {
                MemoryUtil.memFree((Buffer)memAllocFloat);
            }
            GL33C.glDrawArrays(4, 0, Fx.count / 13);
            Fx.count = 0;
        }
    }
    
    static {
        Fx.data = new float[39936];
        Fx.program = -1;
        Fx.scale = 1.0f;
        Fx.opacity = 1.0f;
    }
}

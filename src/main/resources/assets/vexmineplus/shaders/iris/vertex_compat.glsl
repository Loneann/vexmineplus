vec4 vexmineplus_vertex() {
    vec4 vexmineplus_position = gl_Vertex;
    vexmineplus_position.y += vexmineplus_lift(vexmineplus_position.xyz);
    return vexmineplus_position;
}

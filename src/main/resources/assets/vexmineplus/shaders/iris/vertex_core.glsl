vec3 vexmineplus_vaPosition() {
    vec3 vexmineplus_position = vaPosition + chunkOffset;
    vexmineplus_position.y += vexmineplus_lift(vexmineplus_position);
    return vexmineplus_position - chunkOffset;
}

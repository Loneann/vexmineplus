const float VEXMINEPLUS_RING_GAIN = 0.6;
const float VEXMINEPLUS_RING_WIDTH = 7.0;
const float VEXMINEPLUS_RING_RAMP = 28.0;
const float VEXMINEPLUS_WAVE_SPEED = 28.0;

vec4 vexmineplus_lobbyReveal(vec4 color) {
    if (vexmineplus_waveFront <= 0.0) {
        discard;
    }
    if (vexmineplus_waveFront < VEXMINEPLUS_RING_WIDTH) {
        float ring = 1.0 - clamp(vexmineplus_waveFront / VEXMINEPLUS_RING_WIDTH, 0.0, 1.0);
        ring *= smoothstep(VEXMINEPLUS_RING_WIDTH, VEXMINEPLUS_RING_WIDTH + VEXMINEPLUS_RING_RAMP, u_PolyLobbyWave.x * VEXMINEPLUS_WAVE_SPEED);
        vec3 tint = u_FogColor.rgb / max(max(u_FogColor.r, max(u_FogColor.g, u_FogColor.b)), 0.05);
        color.rgb += mix(tint, vec3(1.0), ring) * VEXMINEPLUS_RING_GAIN * ring * ring;
    }
    return color;
}

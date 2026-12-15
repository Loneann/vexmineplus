const float VEXMINEPLUS_WAVE_WIDTH = 10.0;
const float VEXMINEPLUS_WAVE_DEPTH = 4.0;
const float VEXMINEPLUS_WAVE_CREST = 0.5;

float vexmineplus_front(vec3 vexmineplus_position) {
    if (vexmineplus_LobbyWave == vec4(0.0)) {
        return 1.0;
    }
    float fromAim = max(dot(vexmineplus_position.xz, vexmineplus_LobbyWave.xy) - vexmineplus_LobbyWave.z, 0.0);
    return vexmineplus_LobbyWave.w - fromAim;
}

float vexmineplus_lift(vec3 vexmineplus_position) {
    if (vexmineplus_LobbyWave == vec4(0.0)) {
        return 0.0;
    }
    float risen = clamp(vexmineplus_front(vexmineplus_position) / VEXMINEPLUS_WAVE_WIDTH, 0.0, 1.0);
    float eased = risen * risen * (3.0 - 2.0 * risen);
    float crest = sin(risen * 3.14159) * VEXMINEPLUS_WAVE_CREST;
    return (eased - 1.0) * VEXMINEPLUS_WAVE_DEPTH + crest;
}

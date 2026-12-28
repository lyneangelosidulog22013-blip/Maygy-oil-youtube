package app.margyoil.extension;

public class MargyOilEngine {
    public float waveX = 0.1f;
    public float waveVelocity = 0f;
    public float targetX = 0.1f;

    public float trailX = 0.1f;
    public float trailVelocity = 0f;

    public float bulge = 1f;
    public float bulgeVelocity = 0f;

    public float timeSeconds = 0f;

    public void impulseTabSwitch(float normX) {
        targetX = Math.max(0.05f, Math.min(0.95f, normX));
        bulgeVelocity += 2.6f;
    }

    public void step(float dtRaw, float viscosity) {
        float dt = Math.max(0.001f, Math.min(0.05f, dtRaw));
        timeSeconds += dt;
        float v = Math.max(0f, Math.min(1f, viscosity));

        // Water (0) = fast & splashy; Honey (1) = slow & heavy
        float stiffness = lerp(240f, 38f, v);
        float damping = lerp(11f, 26f, v);
        float force = (targetX - waveX) * stiffness;
        waveVelocity += (force - waveVelocity * damping) * dt;
        waveX += waveVelocity * dt;

        float trailStiff = lerp(160f, 22f, v);
        float trailDamp = lerp(12f, 24f, v);
        float trailForce = (waveX - trailX) * trailStiff;
        trailVelocity += (trailForce - trailVelocity * trailDamp) * dt;
        trailX += trailVelocity * dt;

        float bulgeStiff = lerp(180f, 52f, v);
        float bulgeDamp = lerp(8.5f, 18f, v);
        float bulgeForce = (1f - bulge) * bulgeStiff;
        bulgeVelocity += (bulgeForce - bulgeVelocity * bulgeDamp) * dt;
        bulge = Math.max(0.65f, Math.min(1.45f, bulge + bulgeVelocity * dt));
    }

    public float ambientRipple(float xNorm, float viscosity) {
        float amp = lerp(0.08f, 0.025f, viscosity);
        float speed = lerp(3.4f, 0.9f, viscosity);
        float d = xNorm - waveX;
        return (float) (Math.sin(xNorm * 10f + timeSeconds * speed) * amp * Math.exp(-(d * d) * 18f));
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}

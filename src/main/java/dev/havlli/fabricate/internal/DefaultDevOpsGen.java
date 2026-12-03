package dev.havlli.fabricate.internal;

import dev.havlli.fabricate.DevOpsGen;
import dev.havlli.fabricate.internal.provider.DevOps;

public final class DefaultDevOpsGen implements DevOpsGen {

    private final DevOps provider;

    public DefaultDevOpsGen(DevOps provider) {
        this.provider = provider;
    }

    @Override
    public String semver() {
        return provider.semver();
    }

    @Override
    public String semverPreRelease() {
        return provider.semverPreRelease();
    }

    @Override
    public String gitSha() {
        return provider.gitSha();
    }

    @Override
    public String gitShaShort() {
        return provider.gitShaShort();
    }

    @Override
    public String environment() {
        return provider.environment();
    }

    @Override
    public String logLevel() {
        return provider.logLevel();
    }

    @Override
    public String httpMethod() {
        return provider.httpMethod();
    }

    @Override
    public int httpStatus() {
        return provider.httpStatus();
    }

    @Override
    public String branchName() {
        return provider.branchName();
    }

    @Override
    public String cloudRegion() {
        return provider.cloudRegion();
    }

    @Override
    public String podName() {
        return provider.podName();
    }

    @Override
    public String namespace() {
        return provider.namespace();
    }

    @Override
    public String dockerImage() {
        return provider.dockerImage();
    }

    @Override
    public long latencyMs() {
        return provider.latencyMs();
    }
}

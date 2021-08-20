package com.intermarche.moninter.domain.remoteconfig.onboardingtemplates

import io.reactivex.Single

interface RemoteOnboardingTemplatesRepo {
    fun fetchRemoteOnboardingTemplates(): Single<OnboardingTemplates>
}


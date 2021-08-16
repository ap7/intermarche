package com.intermarche.moninter.data.network.remoteconfig

import com.intermarche.moninter.data.network.remoteconfig.remoteonboardings.OnboardingTemplatesJson
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.OnboardingTemplates
import com.intermarche.moninter.domain.remoteconfig.OnboardingTemplates.RemoteOnboardingTemplatesRepo
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.featureflipping.REMOTE_ONBOARDING_TEMPLATES_KEY
import io.reactivex.Single

class RemoteOnboardingTemplatesImpl(val remoteConfigContract: RemoteConfigContract) : RemoteOnboardingTemplatesRepo {

    override fun fetchRemoteOnboardingTemplates(): Single<OnboardingTemplates> {
        return remoteConfigContract.getRemoteConfigString(REMOTE_ONBOARDING_TEMPLATES_KEY)
                .map {
                    buildGson().fromJson(it, OnboardingTemplatesJson::class.java).toDomain()
                }.firstOrError()
    }

}

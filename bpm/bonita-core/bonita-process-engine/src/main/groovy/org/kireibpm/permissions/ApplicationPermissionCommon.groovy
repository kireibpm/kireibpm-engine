package org.kireibpm.permissions

import org.kireibpm.engine.api.APIAccessor
import org.kireibpm.engine.business.application.Application
import org.kireibpm.engine.business.application.ApplicationVisibility
import org.kireibpm.engine.profile.ProfileCriterion
import org.kireibpm.engine.session.APISession

class ApplicationPermissionCommon {

    boolean isAppAllowed(Application application, APIAccessor apiAccessor, APISession apiSession) {
        def profileId = application.getProfileId()
        def profileAPI = apiAccessor.getProfileAPI()
        def applicationVisibility = application.getVisibility()
        if (applicationVisibility != null) {
            if (applicationVisibility == ApplicationVisibility.ALL) {
                return true
            } else if (applicationVisibility == ApplicationVisibility.TECHNICAL_USER) {
                return apiSession.isTechnicalUser()
            }
        }
        def index = 0
        def profile
        def list = []
        while ((list = profileAPI.getProfilesForUser(apiSession.getUserId(), index, 100, ProfileCriterion.ID_ASC)).size() == 100 && (profile = list.find { it.getId() == profileId }) == null) {
            index += 100
        }
        return profile != null || list.find { it.getId() == profileId } != null
    }
}

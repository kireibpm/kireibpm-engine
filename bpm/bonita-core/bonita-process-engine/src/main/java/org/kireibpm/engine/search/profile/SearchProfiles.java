/**
 * Copyright (C) 2019 Bonitasoft S.A.
 * Bonitasoft, 32 rue Gustave Eiffel - 38000 Grenoble
 * This library is free software; you can redistribute it and/or modify it under the terms
 * of the GNU Lesser General Public License as published by the Free Software Foundation
 * version 2.1 of the License.
 * This library is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 * You should have received a copy of the GNU Lesser General Public License along with this
 * program; if not, write to the Free Software Foundation, Inc., 51 Franklin Street, Fifth
 * Floor, Boston, MA 02110-1301, USA.
 **/
package org.kireibpm.engine.search.profile;

import java.util.List;

import org.kireibpm.engine.persistence.QueryOptions;
import org.kireibpm.engine.persistence.SBonitaReadException;
import org.kireibpm.engine.profile.Profile;
import org.kireibpm.engine.profile.ProfileService;
import org.kireibpm.engine.profile.model.SProfile;
import org.kireibpm.engine.search.AbstractSearchEntity;
import org.kireibpm.engine.search.SearchOptions;
import org.kireibpm.engine.search.descriptor.SearchProfileDescriptor;
import org.kireibpm.engine.service.ModelConvertor;

/**
 * @author Celine Souchet
 */
public class SearchProfiles extends AbstractSearchEntity<Profile, SProfile> {

    private final ProfileService profileService;

    public SearchProfiles(final ProfileService profileService, final SearchProfileDescriptor searchProfileDescriptor,
            final SearchOptions options) {
        super(searchProfileDescriptor, options);
        this.profileService = profileService;
    }

    @Override
    public long executeCount(final QueryOptions queryOptions) throws SBonitaReadException {
        return profileService.getNumberOfProfiles(queryOptions);
    }

    @Override
    public List<SProfile> executeSearch(final QueryOptions queryOptions) throws SBonitaReadException {
        return profileService.searchProfiles(queryOptions);
    }

    @Override
    public List<Profile> convertToClientObjects(final List<SProfile> serverObjects) {
        return ModelConvertor.toProfiles(serverObjects);
    }

}

/**
 * Copyright (C) 2022 Bonitasoft S.A.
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
package org.kireibpm.web.rest.server.engineclient;

import java.util.List;

import org.kireibpm.engine.api.IdentityAPI;
import org.kireibpm.engine.exception.CreationException;
import org.kireibpm.engine.exception.DeletionException;
import org.kireibpm.engine.exception.UpdateException;
import org.kireibpm.engine.identity.CustomUserInfo;
import org.kireibpm.engine.identity.CustomUserInfoDefinition;
import org.kireibpm.engine.identity.CustomUserInfoDefinitionCreator;
import org.kireibpm.engine.identity.CustomUserInfoValue;
import org.kireibpm.engine.search.SearchOptions;
import org.kireibpm.engine.search.SearchResult;
import org.kireibpm.web.toolkit.client.common.exception.api.APIException;
import org.kireibpm.web.toolkit.client.common.exception.api.APIItemNotFoundException;
import org.kireibpm.web.toolkit.client.common.i18n.T_;
import org.kireibpm.web.toolkit.client.common.texttemplate.Arg;
import org.kireibpm.web.toolkit.client.data.APIID;

/**
 * @author Vincent Elcrin
 */
public class CustomUserInfoEngineClient {

    private final IdentityAPI identity;

    public CustomUserInfoEngineClient(IdentityAPI identity) {
        this.identity = identity;
    }

    public CustomUserInfoDefinition createDefinition(CustomUserInfoDefinitionCreator creator) {
        try {
            return identity.createCustomUserInfoDefinition(creator);
        } catch (CreationException e) {
            throw new APIException(new T_("An error occurred while creating a definition"), e);
        }
    }

    public void deleteDefinition(long id) {
        try {
            identity.deleteCustomUserInfoDefinition(id);
        } catch (DeletionException e) {
            throw new APIException(
                    new T_("An error occurred while deleting an item with the id %id%", new Arg("id", id)), e);
        }
    }

    public List<CustomUserInfoDefinition> listDefinitions(int startIndex, int maxResult) {
        return identity.getCustomUserInfoDefinitions(startIndex, maxResult);
    }

    public long countDefinitions() {
        return identity.getNumberOfCustomInfoDefinitions();
    }

    public List<CustomUserInfo> listCustomInformation(long userId, int startIndex, int maxResult) {
        return identity.getCustomUserInfo(userId, startIndex, maxResult);
    }

    public SearchResult<CustomUserInfoValue> searchCustomUserInfoValues(SearchOptions options) {
        return identity.searchCustomUserInfoValues(options);
    }

    public CustomUserInfoValue setCustomUserInfoValue(long definitionId, long userId, String value) {
        try {
            return identity.setCustomUserInfoValue(definitionId, userId, value);
        } catch (UpdateException e) {
            throw new APIItemNotFoundException(org.kireibpm.web.rest.model.identity.CustomUserInfoDefinition.TOKEN,
                    APIID.makeAPIID(definitionId, userId));
        }
    }
}

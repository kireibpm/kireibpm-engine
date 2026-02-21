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
package org.kireibpm.console.common.server.servlet;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.kireibpm.engine.api.APIClient;
import org.kireibpm.engine.api.IdentityAPI;
import org.kireibpm.engine.exception.NotFoundException;
import org.kireibpm.engine.exception.UpdateException;
import org.kireibpm.engine.identity.Icon;
import org.kireibpm.engine.identity.User;
import org.kireibpm.engine.identity.UserNotFoundException;
import org.kireibpm.engine.identity.UserUpdater;
import org.kireibpm.engine.session.APISession;
import org.kireibpm.web.toolkit.client.common.exception.api.APIException;
import org.kireibpm.web.toolkit.client.common.exception.api.APIItemNotFoundException;
import org.kireibpm.web.toolkit.client.common.exception.api.APIMalformedUrlException;
import org.kireibpm.web.toolkit.client.common.exception.http.ServerException;
import org.kireibpm.web.toolkit.client.data.APIID;

/**
 * @author Anthony Birembaut
 * @author Baptiste Mesta
 */
public class OrganizationIconServlet extends IconServlet {

    @Override
    protected Optional<IconContent> retrieveIcon(Long iconId, APISession apiSession) {
        IdentityAPI identityAPI = getIdentityApi(apiSession);
        Icon icon;
        try {
            icon = identityAPI.getIcon(iconId);
        } catch (NotFoundException e) {
            return Optional.empty();
        }
        return Optional.of(new IconContent(icon.getContent(), icon.getMimeType()));
    }

    @Override
    protected void deleteIcon(Long entityId, APISession apiSession, HttpServletRequest request) throws ServerException {
        String entityType = request.getParameter("type");
        if (entityType == null || !entityType.equals("user")) {
            throw new APIMalformedUrlException(request.getRequestURL().toString(),
                    "Cannot delete a non-user icon. Provide type=user as a query parameter.");
        }
        IdentityAPI identityAPI = getIdentityApi(apiSession);
        UserUpdater updater = new UserUpdater();
        updater.setIcon(null, null);
        try {
            identityAPI.updateUser(entityId, updater);
        } catch (UserNotFoundException e) {
            throw new APIItemNotFoundException(User.class.getName(), APIID.makeAPIID(entityId));
        } catch (UpdateException e) {
            throw new APIException(e);
        }
    }

    IdentityAPI getIdentityApi(APISession apiSession) {
        return new APIClient(apiSession).getIdentityAPI();
    }

}

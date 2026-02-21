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
package org.kireibpm.engine.api.impl.transaction.identity;

import java.util.List;

import org.kireibpm.engine.commons.exceptions.SBonitaException;
import org.kireibpm.engine.commons.transaction.TransactionContent;
import org.kireibpm.engine.identity.IdentityService;
import org.kireibpm.engine.identity.model.SUserMembership;

/**
 * @author Lu Kai
 * @author Matthieu Chaffotte
 */
public class AddUserMemberships implements TransactionContent {

    private final List<Long> userIds;

    private final IdentityService identityService;

    private final long groupId;

    private final long roleId;

    private final long currentUserId;

    public AddUserMemberships(final long groupId, final long roleId, final List<Long> userIds,
            final IdentityService identityService, final long currentUserId) {
        this.groupId = groupId;
        this.roleId = roleId;
        this.userIds = userIds;
        this.identityService = identityService;
        this.currentUserId = currentUserId;
    }

    @Override
    public void execute() throws SBonitaException {

        for (final long userId : userIds) {
            final SUserMembership userMembership = SUserMembership.builder().userId(userId).groupId(groupId)
                    .roleId(roleId)
                    .assignedBy(currentUserId).build();
            identityService.createUserMembership(userMembership);
        }
    }

}

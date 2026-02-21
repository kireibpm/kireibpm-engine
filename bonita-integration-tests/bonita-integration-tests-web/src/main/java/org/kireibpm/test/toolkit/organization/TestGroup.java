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
package org.kireibpm.test.toolkit.organization;

import org.kireibpm.engine.api.IdentityAPI;
import org.kireibpm.engine.identity.Group;
import org.kireibpm.engine.identity.GroupCreator;
import org.kireibpm.engine.session.APISession;
import org.kireibpm.test.toolkit.bpm.TestActor;
import org.kireibpm.test.toolkit.exception.TestToolkitException;

/**
 * @author Vincent Elcrin
 */
public class TestGroup implements TestActor {

    private final Group group;

    public TestGroup(final GroupCreator creator) {
        this.group = createGroup(TestToolkitCtx.getInstance().getInitiator().getSession(), creator);
    }

    private Group createGroup(APISession apiSession, GroupCreator creator) {
        final IdentityAPI identityAPI = new IdentityAccessor().getIdentityAPI(apiSession);
        try {
            return identityAPI.createGroup(creator);
        } catch (final Exception e) {
            throw new TestToolkitException("Can't create group", e);
        }
    }

    public void delete() throws Exception {
        final IdentityAPI identityAPI = new IdentityAccessor()
                .getIdentityAPI(TestToolkitCtx.getInstance().getInitiator().getSession());
        try {
            identityAPI.deleteGroup(this.group.getId());
        } catch (final Exception e) {
            throw new TestToolkitException("Can't delete group", e);
        }
    }

    public long getId() {
        return this.group.getId();
    }
}

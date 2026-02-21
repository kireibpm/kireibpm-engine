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
package org.kireibpm.console.common.server.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.kireibpm.console.common.server.utils.TenantsManagementUtils.isDefaultTenantPaused;

import org.kireibpm.engine.api.LoginAPI;
import org.kireibpm.engine.api.TenantAPIAccessor;
import org.kireibpm.engine.api.TenantAdministrationAPI;
import org.kireibpm.engine.session.APISession;
import org.kireibpm.test.toolkit.AbstractJUnitTest;
import org.kireibpm.test.toolkit.organization.TestToolkitCtx;
import org.kireibpm.test.toolkit.organization.TestUser;
import org.kireibpm.test.toolkit.organization.TestUserFactory;
import org.junit.Test;

public class TenantsManagementUtilsIT extends AbstractJUnitTest {

    @Override
    protected TestToolkitCtx getContext() {
        return TestToolkitCtx.getInstance();
    }

    @Override
    protected TestUser getInitiator() {
        return TestUserFactory.getJohnCarpenter();
    }

    @Override
    protected void testSetUp() throws Exception {
        new PlatformManagementUtils().initializePlatformConfiguration();
    }

    @Override
    protected void testTearDown() {
    }

    @Test
    public void isDefaultTenantPausedShouldTellIfTenantIsPaused() throws Exception {

        //tenant is not paused
        assertThat(isDefaultTenantPaused()).isFalse();

        pauseTenant();
        assertThat(isDefaultTenantPaused()).isTrue();
        resumeTenant();
    }

    private TenantAdministrationAPI loginAndGetTenantAdministrationAPI() throws Exception {
        final LoginAPI loginAPI = TenantAPIAccessor.getLoginAPI();
        APISession technicalUserSession = loginAPI.login(TenantsManagementUtils.getTechnicalUserUsername(),
                TenantsManagementUtils.getTechnicalUserPassword());
        return TenantAPIAccessor.getTenantAdministrationAPI(technicalUserSession);
    }

    private void pauseTenant() throws Exception {
        TenantAdministrationAPI tenantAdministrationAPI = loginAndGetTenantAdministrationAPI();
        tenantAdministrationAPI.pause();
    }

    private void resumeTenant() throws Exception {
        TenantAdministrationAPI tenantAdministrationAPI = loginAndGetTenantAdministrationAPI();
        tenantAdministrationAPI.resume();
    }

}

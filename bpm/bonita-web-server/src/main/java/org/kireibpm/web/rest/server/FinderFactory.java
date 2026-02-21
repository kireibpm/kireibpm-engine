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
package org.kireibpm.web.rest.server;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.kireibpm.web.rest.server.api.bdm.BusinessDataFindByIdsResource;
import org.kireibpm.web.rest.server.api.bdm.BusinessDataFindByIdsResourceFinder;
import org.kireibpm.web.rest.server.api.bdm.BusinessDataModelResource;
import org.kireibpm.web.rest.server.api.bdm.BusinessDataModelResourceFinder;
import org.kireibpm.web.rest.server.api.bdm.BusinessDataQueryResource;
import org.kireibpm.web.rest.server.api.bdm.BusinessDataQueryResourceFinder;
import org.kireibpm.web.rest.server.api.bdm.BusinessDataReferenceResource;
import org.kireibpm.web.rest.server.api.bdm.BusinessDataReferenceResourceFinder;
import org.kireibpm.web.rest.server.api.bdm.BusinessDataReferencesResource;
import org.kireibpm.web.rest.server.api.bdm.BusinessDataReferencesResourceFinder;
import org.kireibpm.web.rest.server.api.bdm.BusinessDataResource;
import org.kireibpm.web.rest.server.api.bdm.BusinessDataResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.cases.ArchivedCaseContextResource;
import org.kireibpm.web.rest.server.api.bpm.cases.ArchivedCaseContextResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.cases.ArchivedCaseVariableResource;
import org.kireibpm.web.rest.server.api.bpm.cases.ArchivedCaseVariableResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.cases.ArchivedCaseVariablesResource;
import org.kireibpm.web.rest.server.api.bpm.cases.ArchivedCaseVariablesResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.cases.CaseContextResource;
import org.kireibpm.web.rest.server.api.bpm.cases.CaseContextResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.flownode.ActivityVariableResource;
import org.kireibpm.web.rest.server.api.bpm.flownode.ActivityVariableResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.flownode.TimerEventTriggerResource;
import org.kireibpm.web.rest.server.api.bpm.flownode.TimerEventTriggerResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.flownode.UserTaskContextResource;
import org.kireibpm.web.rest.server.api.bpm.flownode.UserTaskContextResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.flownode.UserTaskContractResource;
import org.kireibpm.web.rest.server.api.bpm.flownode.UserTaskContractResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.flownode.UserTaskExecutionResource;
import org.kireibpm.web.rest.server.api.bpm.flownode.UserTaskExecutionResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.flownode.archive.ArchivedActivityVariableResource;
import org.kireibpm.web.rest.server.api.bpm.flownode.archive.ArchivedActivityVariableResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.flownode.archive.ArchivedUserTaskContextResource;
import org.kireibpm.web.rest.server.api.bpm.flownode.archive.ArchivedUserTaskContextResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.message.BPMMessageResource;
import org.kireibpm.web.rest.server.api.bpm.message.BPMMessageResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.process.ProcessContractResource;
import org.kireibpm.web.rest.server.api.bpm.process.ProcessContractResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.process.ProcessDefinitionDesignResource;
import org.kireibpm.web.rest.server.api.bpm.process.ProcessDefinitionDesignResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.process.ProcessInstantiationResource;
import org.kireibpm.web.rest.server.api.bpm.process.ProcessInstantiationResourceFinder;
import org.kireibpm.web.rest.server.api.bpm.signal.BPMSignalResource;
import org.kireibpm.web.rest.server.api.bpm.signal.BPMSignalResourceFinder;
import org.kireibpm.web.rest.server.api.form.FormMappingResource;
import org.kireibpm.web.rest.server.api.form.FormMappingResourceFinder;
import org.kireibpm.web.rest.server.api.system.I18nTanslationResourceFinder;
import org.kireibpm.web.rest.server.api.system.I18nTranslationResource;
import org.restlet.resource.Finder;
import org.restlet.resource.ServerResource;

public class FinderFactory {

    protected final Map<Class<? extends ServerResource>, ResourceFinder> finders;
    final List<ResourceFinder> resourceFinders = new ArrayList<>();

    public FinderFactory() {
        finders = getDefaultFinders();
        createResourceFinderList(finders);
    }

    public FinderFactory(final Map<Class<? extends ServerResource>, ResourceFinder> finders) {
        this.finders = finders;
        createResourceFinderList(finders);

    }

    private void createResourceFinderList(final Map<Class<? extends ServerResource>, ResourceFinder> finders) {
        for (final Map.Entry<Class<? extends ServerResource>, ResourceFinder> classFinderEntry : finders.entrySet()) {
            final ResourceFinder resourceFinder = classFinderEntry.getValue();
            resourceFinders.add(resourceFinder);
            resourceFinder.setFinderFactory(this);
        }
    }

    protected Map<Class<? extends ServerResource>, ResourceFinder> getDefaultFinders() {
        final Map<Class<? extends ServerResource>, ResourceFinder> finders = new HashMap<>();
        finders.put(ActivityVariableResource.class, new ActivityVariableResourceFinder());
        finders.put(TimerEventTriggerResource.class, new TimerEventTriggerResourceFinder());
        finders.put(BPMMessageResource.class, new BPMMessageResourceFinder());
        finders.put(BPMSignalResource.class, new BPMSignalResourceFinder());
        finders.put(CaseContextResource.class, new CaseContextResourceFinder());
        finders.put(ArchivedCaseContextResource.class, new ArchivedCaseContextResourceFinder());
        finders.put(BusinessDataResource.class, new BusinessDataResourceFinder());
        finders.put(BusinessDataReferenceResource.class, new BusinessDataReferenceResourceFinder());
        finders.put(BusinessDataFindByIdsResource.class, new BusinessDataFindByIdsResourceFinder());
        finders.put(BusinessDataReferencesResource.class, new BusinessDataReferencesResourceFinder());
        finders.put(BusinessDataQueryResource.class, new BusinessDataQueryResourceFinder());
        finders.put(FormMappingResource.class, new FormMappingResourceFinder());
        finders.put(UserTaskContractResource.class, new UserTaskContractResourceFinder());
        finders.put(UserTaskExecutionResource.class, new UserTaskExecutionResourceFinder());
        finders.put(UserTaskContextResource.class, new UserTaskContextResourceFinder());
        finders.put(ArchivedUserTaskContextResource.class, new ArchivedUserTaskContextResourceFinder());
        finders.put(ProcessContractResource.class, new ProcessContractResourceFinder());
        finders.put(ProcessDefinitionDesignResource.class, new ProcessDefinitionDesignResourceFinder());
        finders.put(ProcessInstantiationResource.class, new ProcessInstantiationResourceFinder());
        finders.put(BusinessDataModelResource.class, new BusinessDataModelResourceFinder());
        finders.put(I18nTranslationResource.class, new I18nTanslationResourceFinder());
        finders.put(ArchivedCaseVariableResource.class, new ArchivedCaseVariableResourceFinder());
        finders.put(ArchivedCaseVariablesResource.class, new ArchivedCaseVariablesResourceFinder());
        finders.put(ArchivedActivityVariableResource.class, new ArchivedActivityVariableResourceFinder());

        return finders;
    }

    public Finder create(final Class<? extends ServerResource> clazz) {
        final Finder finder = finders.get(clazz);
        if (finder == null) {
            throw new RuntimeException("Finder unimplemented for class " + clazz);
        }
        return finder;
    }

    public Finder createExtensionResource() {
        return new ApiExtensionResourceFinder();
    }

    public ResourceFinder getResourceFinderFor(final Serializable object) {
        for (final ResourceFinder resourceFinder : resourceFinders) {
            if (resourceFinder.handlesResource(object)) {
                return resourceFinder;
            }

        }
        return null;
    }

    public Serializable getContextResultElement(final Serializable object) {
        final ResourceFinder resourceFinderFor = getResourceFinderFor(object);
        if (resourceFinderFor != null) {
            return resourceFinderFor.toClientObject(object);
        }
        return object;
    }

}

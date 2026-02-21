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
package org.kireibpm.engine.api.impl.resolver;

import java.util.Collections;
import java.util.List;

import org.kireibpm.engine.bpm.bar.BarResource;
import org.kireibpm.engine.bpm.bar.BusinessArchive;
import org.kireibpm.engine.bpm.bar.BusinessArchiveBuilder;
import org.kireibpm.engine.bpm.process.Problem;
import org.kireibpm.engine.commons.exceptions.SBonitaException;
import org.kireibpm.engine.commons.exceptions.SObjectModificationException;
import org.kireibpm.engine.core.process.definition.model.SProcessDefinition;
import org.kireibpm.engine.exception.BonitaException;
import org.kireibpm.engine.persistence.SBonitaReadException;
import org.kireibpm.engine.recorder.SRecorderException;
import org.kireibpm.engine.resources.BARResourceType;
import org.kireibpm.engine.resources.ProcessResourcesService;

/**
 * @author Baptiste Mesta
 */
public class DocumentInitialValueArtifactManager extends BARResourceArtifactManager {

    public static final String FOLDER = "documents";

    public DocumentInitialValueArtifactManager(ProcessResourcesService processResourcesService) {
        super(processResourcesService);
    }

    @Override
    public boolean deploy(BusinessArchive businessArchive, SProcessDefinition processDefinition)
            throws BonitaException, SBonitaException {
        saveResources(businessArchive, processDefinition, FOLDER, BARResourceType.DOCUMENT);
        return true;
    }

    @Override
    public List<Problem> checkResolution(SProcessDefinition processDefinition) {
        return Collections.emptyList();
    }

    @Override
    public void delete(SProcessDefinition processDefinition)
            throws SObjectModificationException, SBonitaReadException, SRecorderException {
        processResourcesService.removeAll(processDefinition.getId(), BARResourceType.DOCUMENT);
    }

    @Override
    public void exportToBusinessArchive(long processDefinitionId, BusinessArchiveBuilder businessArchiveBuilder)
            throws SBonitaException {
        exportResourcesToBusinessArchive(processDefinitionId, businessArchiveBuilder, BARResourceType.DOCUMENT);
    }

    @Override
    void addToBusinessArchive(BusinessArchiveBuilder businessArchiveBuilder, BarResource resource) {
        businessArchiveBuilder.addDocumentResource(resource);
    }
}

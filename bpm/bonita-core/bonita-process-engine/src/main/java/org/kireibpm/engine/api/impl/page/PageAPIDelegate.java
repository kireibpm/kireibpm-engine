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
package org.kireibpm.engine.api.impl.page;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;

import lombok.extern.slf4j.Slf4j;
import org.kireibpm.engine.api.impl.converter.PageModelConverter;
import org.kireibpm.engine.api.impl.resolver.BusinessArchiveArtifactsManager;
import org.kireibpm.engine.api.impl.transaction.page.SearchPages;
import org.kireibpm.engine.builder.BuilderFactory;
import org.kireibpm.engine.commons.exceptions.SBonitaException;
import org.kireibpm.engine.commons.exceptions.SObjectAlreadyExistsException;
import org.kireibpm.engine.commons.exceptions.SObjectModificationException;
import org.kireibpm.engine.commons.exceptions.SObjectNotFoundException;
import org.kireibpm.engine.core.form.FormMappingService;
import org.kireibpm.engine.core.form.SFormMapping;
import org.kireibpm.engine.exception.AlreadyExistsException;
import org.kireibpm.engine.exception.CreationException;
import org.kireibpm.engine.exception.DeletionException;
import org.kireibpm.engine.exception.InvalidPageTokenException;
import org.kireibpm.engine.exception.InvalidPageZipContentException;
import org.kireibpm.engine.exception.InvalidPageZipInconsistentException;
import org.kireibpm.engine.exception.InvalidPageZipMissingAPropertyException;
import org.kireibpm.engine.exception.InvalidPageZipMissingIndexException;
import org.kireibpm.engine.exception.InvalidPageZipMissingPropertiesException;
import org.kireibpm.engine.exception.RetrieveException;
import org.kireibpm.engine.exception.SearchException;
import org.kireibpm.engine.exception.UpdateException;
import org.kireibpm.engine.exception.UpdatingWithInvalidPageTokenException;
import org.kireibpm.engine.exception.UpdatingWithInvalidPageZipContentException;
import org.kireibpm.engine.form.FormMappingSearchDescriptor;
import org.kireibpm.engine.page.Page;
import org.kireibpm.engine.page.PageCreator;
import org.kireibpm.engine.page.PageMappingService;
import org.kireibpm.engine.page.PageNotFoundException;
import org.kireibpm.engine.page.PageNotFoundException.PageAttribute;
import org.kireibpm.engine.page.PageService;
import org.kireibpm.engine.page.PageUpdater;
import org.kireibpm.engine.page.SInvalidPageTokenException;
import org.kireibpm.engine.page.SInvalidPageZipException;
import org.kireibpm.engine.page.SInvalidPageZipInconsistentException;
import org.kireibpm.engine.page.SInvalidPageZipMissingAPropertyException;
import org.kireibpm.engine.page.SInvalidPageZipMissingIndexException;
import org.kireibpm.engine.page.SInvalidPageZipMissingPropertiesException;
import org.kireibpm.engine.page.SPage;
import org.kireibpm.engine.page.SPageMapping;
import org.kireibpm.engine.page.SPageUpdateBuilder;
import org.kireibpm.engine.page.SPageUpdateBuilderFactory;
import org.kireibpm.engine.persistence.FilterOption;
import org.kireibpm.engine.persistence.OrderByOption;
import org.kireibpm.engine.persistence.OrderByType;
import org.kireibpm.engine.persistence.QueryOptions;
import org.kireibpm.engine.persistence.SBonitaReadException;
import org.kireibpm.engine.recorder.model.EntityUpdateDescriptor;
import org.kireibpm.engine.search.SearchOptions;
import org.kireibpm.engine.search.SearchResult;
import org.kireibpm.engine.search.descriptor.SearchEntitiesDescriptor;
import org.kireibpm.engine.service.ServiceAccessor;
import org.kireibpm.engine.service.ServiceAccessorSingleton;

/**
 * @author Emmanuel Duchastenier
 */
@Slf4j
public class PageAPIDelegate {

    private static PageAPIDelegate pageAPIDelegate = null;

    private final PageService pageService;
    private final SearchEntitiesDescriptor searchEntitiesDescriptor;
    private final ServiceAccessor serviceAccessor;
    private final PageMappingService pageMappingService;
    private final FormMappingService formMappingService;
    private final BusinessArchiveArtifactsManager businessArchiveArtifactsManager;

    private PageAPIDelegate(ServiceAccessor serviceAccessor,
            BusinessArchiveArtifactsManager businessArchiveArtifactsManager,
            PageService pageService, PageMappingService pageMappingService,
            FormMappingService formMappingService, SearchEntitiesDescriptor searchEntitiesDescriptor) {
        this.serviceAccessor = serviceAccessor;
        this.businessArchiveArtifactsManager = businessArchiveArtifactsManager;
        this.pageService = pageService;
        this.pageMappingService = pageMappingService;
        this.formMappingService = formMappingService;
        this.searchEntitiesDescriptor = searchEntitiesDescriptor;
    }

    public static PageAPIDelegate getInstance() {
        if (pageAPIDelegate == null) {
            ServiceAccessor serviceAccessor = ServiceAccessorSingleton.getInstance();
            pageAPIDelegate = new PageAPIDelegate(serviceAccessor,
                    serviceAccessor.getBusinessArchiveArtifactsManager(),
                    serviceAccessor.getPageService(),
                    serviceAccessor.getPageMappingService(),
                    serviceAccessor.getFormMappingService(),
                    serviceAccessor.getSearchEntitiesDescriptor());
        }
        return pageAPIDelegate;
    }

    public Page getPage(final long pageId) throws PageNotFoundException {
        try {
            return convertToPage(pageService.getPage(pageId));
        } catch (final SBonitaReadException e) {
            throw new PageNotFoundException(e);
        } catch (final SObjectNotFoundException e) {
            throw new PageNotFoundException(e);
        }
    }

    public byte[] getPageContent(final long pageId) throws PageNotFoundException {
        try {
            return pageService.getPageContent(pageId);
        } catch (final SBonitaReadException e) {
            throw new PageNotFoundException(e);

        } catch (final SObjectNotFoundException e) {
            throw new PageNotFoundException(e);
        }
    }

    public SearchResult<Page> searchPages(final SearchOptions searchOptions) throws SearchException {
        final SearchPages searchPages = getSearchPages(searchOptions);
        try {
            searchPages.execute();
            return searchPages.getResult();
        } catch (final SBonitaException sbe) {
            throw new SearchException(sbe);
        }
    }

    protected SearchPages getSearchPages(final SearchOptions searchOptions) {
        return new SearchPages(pageService, searchEntitiesDescriptor.getSearchPageDescriptor(), searchOptions);
    }

    public Page createPage(final PageCreator pageCreator, final byte[] content, long userIdFromSession)
            throws AlreadyExistsException, CreationException, InvalidPageTokenException,
            InvalidPageZipContentException {
        final SPage sPage = constructPage(pageCreator, userIdFromSession);

        try {
            final SPage addPage = pageService.addPage(sPage, content);
            return convertToPage(addPage);
        } catch (final SObjectAlreadyExistsException e) {
            throw new AlreadyExistsException("A page already exists with the name " + pageCreator.getName());
        } catch (final SInvalidPageTokenException e) {
            throw new InvalidPageTokenException(e.getMessage(), e);
        } catch (final SInvalidPageZipException e) {
            throw convertException(e);
        } catch (final SBonitaException e) {
            throw new CreationException(e);
        }
    }

    public Page createPage(final String contentName, final byte[] content, long userIdFromSession)
            throws AlreadyExistsException, CreationException, InvalidPageTokenException,
            InvalidPageZipContentException {
        try {
            return convertToPage(pageService.addPage(content, contentName, userIdFromSession));
        } catch (final SObjectAlreadyExistsException e) {
            throw new AlreadyExistsException("A page already exists with the name defined in page zip content");
        } catch (final SInvalidPageTokenException e) {
            throw new InvalidPageTokenException(e.getMessage(), e);
        } catch (final SInvalidPageZipException e) {
            throw convertException(e);
        } catch (final SBonitaException e) {
            throw new CreationException(e);
        }
    }

    public void deletePage(final long pageId) throws DeletionException {
        try {
            pageService.deletePage(pageId);
            final Set<Long> processDefinitionIds = updatePageMappings(pageId);
            for (final Long processDefinitionId : processDefinitionIds) {
                updateProcessResolution(processDefinitionId);
            }
        } catch (final SObjectNotFoundException sonfe) {
            throw new DeletionException(new PageNotFoundException(sonfe));
        } catch (final SBonitaException e) {
            throw new DeletionException(e);
        }
    }

    Set<Long> updatePageMappings(long pageId)
            throws SBonitaReadException, SObjectModificationException, SObjectNotFoundException {
        List<SFormMapping> formMappings;
        QueryOptions queryOptions = new QueryOptions(0, 20,
                Collections.singletonList(new OrderByOption(SFormMapping.class,
                        FormMappingSearchDescriptor.ID, OrderByType.ASC)),
                Collections.singletonList(new FilterOption(SPageMapping.class,
                        FormMappingSearchDescriptor.PAGE_ID, pageId)),
                null);
        final Set<Long> processDefinitionIds = new HashSet<>();
        do {
            formMappings = formMappingService.searchFormMappings(queryOptions);
            for (final SFormMapping formMapping : formMappings) {
                pageMappingService.update(formMapping.getPageMapping(), null);
                processDefinitionIds.add(formMapping.getProcessDefinitionId());
            }
            queryOptions = QueryOptions.getNextPage(queryOptions);
        } while (formMappings.size() == 20);
        return processDefinitionIds;
    }

    private void updateProcessResolution(Long processDefinitionId) {
        businessArchiveArtifactsManager.resolveDependencies(processDefinitionId, serviceAccessor);
    }

    public void deletePages(final List<Long> pageIds) throws DeletionException {
        for (final Long pageId : pageIds) {
            deletePage(pageId);
        }
    }

    public Page getPageByName(final String name) throws PageNotFoundException {
        try {
            final SPage sPage = pageService.getPageByName(name);
            if (sPage == null) {
                throw new PageNotFoundException(name, PageAttribute.NAME);
            }
            return convertToPage(sPage);
        } catch (final SBonitaReadException e) {
            throw new PageNotFoundException(e);
        }
    }

    public Page updatePage(final long pageId, final PageUpdater pageUpdater, long userIdFromSession)
            throws UpdateException, AlreadyExistsException {
        if (pageUpdater == null || pageUpdater.getFields().isEmpty()) {
            throw new UpdateException("The pageUpdater descriptor does not contain field updates");
        }
        final SPage sPage = constructPage(pageUpdater, userIdFromSession);
        final SPageUpdateBuilder pageUpdateBuilder = getPageUpdateBuilder();
        final Map<PageUpdater.PageUpdateField, Serializable> fields = pageUpdater.getFields();
        for (final Entry<PageUpdater.PageUpdateField, Serializable> field : fields.entrySet()) {
            switch (field.getKey()) {
                case NAME:
                    log.warn("Since 7.13 updating the name of a page is no more possible, the update will ignore it.");
                    break;
                case DISPLAY_NAME:
                    pageUpdateBuilder.updateDisplayName(sPage.getDisplayName());
                    break;
                case DESCRIPTION:
                    pageUpdateBuilder.updateDescription(sPage.getDescription());
                    break;
                case CONTENT_NAME:
                    pageUpdateBuilder.updateContentName(sPage.getContentName());
                    break;
                case CONTENT_TYPE:
                    pageUpdateBuilder.updateContentType(sPage.getContentType());
                    break;
                case PROCESS_DEFINITION_ID:
                    pageUpdateBuilder.updateProcessDefinitionId(sPage.getProcessDefinitionId());
                    break;
                default:
                    break;
            }
        }
        pageUpdateBuilder.updateLastModificationDate(System.currentTimeMillis());
        pageUpdateBuilder.updateLastUpdatedBy(userIdFromSession);
        pageUpdateBuilder.markNonProvided();
        SPage updatedPage;
        try {
            updatedPage = pageService.updatePage(pageId, pageUpdateBuilder.done());
            return convertToPage(updatedPage);
        } catch (final SObjectModificationException e) {
            throw new UpdateException(e);
        } catch (final SObjectAlreadyExistsException e) {
            throw new AlreadyExistsException(e);
        } catch (final SInvalidPageTokenException e) {
            throw new UpdatingWithInvalidPageTokenException(e.getMessage(), e);
        }
    }

    public void updatePageContent(final long pageId, final byte[] content, long userIdFromSession)
            throws UpdateException, UpdatingWithInvalidPageTokenException,
            UpdatingWithInvalidPageZipContentException {
        final SPageUpdateBuilder pageUpdateBuilder = getPageUpdateBuilder();
        pageUpdateBuilder.updateLastModificationDate(System.currentTimeMillis());
        pageUpdateBuilder.updateLastUpdatedBy(userIdFromSession);
        pageUpdateBuilder.markNonProvided();
        try {
            pageService.updatePageContent(pageId, content, null, pageUpdateBuilder);
        } catch (final SInvalidPageTokenException e) {
            throw new UpdatingWithInvalidPageTokenException(e.getMessage(), e);
        } catch (final SInvalidPageZipException e) {
            throw new UpdatingWithInvalidPageZipContentException(e.getMessage(), e);
        } catch (final SBonitaException sBonitaException) {
            throw new UpdateException(sBonitaException);
        }
    }

    public Properties getPageProperties(final byte[] content, final boolean checkIfItAlreadyExists)
            throws InvalidPageTokenException, AlreadyExistsException,
            InvalidPageZipMissingPropertiesException, InvalidPageZipMissingIndexException,
            InvalidPageZipInconsistentException,
            InvalidPageZipMissingAPropertyException {
        try {
            return getProperties(content, checkIfItAlreadyExists, pageService);
        } catch (final SInvalidPageTokenException e) {
            throw new InvalidPageTokenException(e.getMessage());
        } catch (final SBonitaReadException e) {
            throw new RetrieveException(e);
        } catch (final SInvalidPageZipMissingAPropertyException e) {
            throw new InvalidPageZipMissingAPropertyException(e.getFields());
        } catch (final SInvalidPageZipInconsistentException e) {
            throw new InvalidPageZipInconsistentException(e.getMessage(), e);
        } catch (final SInvalidPageZipMissingIndexException e) {
            throw new InvalidPageZipMissingIndexException();
        } catch (final SInvalidPageZipMissingPropertiesException e) {
            throw new InvalidPageZipMissingPropertiesException();
        }
    }

    protected SPageUpdateBuilder getPageUpdateBuilder() {
        return BuilderFactory.get(SPageUpdateBuilderFactory.class).createNewInstance(new EntityUpdateDescriptor());
    }

    protected Page convertToPage(final SPage addPage) {
        return new PageModelConverter().toPage(addPage);
    }

    protected SPage constructPage(final PageCreator pageCreator, final long userId) {
        return new PageModelConverter().constructSPage(pageCreator, userId);
    }

    protected SPage constructPage(final PageUpdater pageUpdater, final long userId) {
        return new PageModelConverter().constructSPage(pageUpdater, userId);
    }

    private Properties getProperties(final byte[] content, final boolean checkIfItAlreadyExists,
            final PageService pageService)
            throws SInvalidPageZipMissingIndexException,
            SInvalidPageZipMissingAPropertyException, SInvalidPageZipInconsistentException,
            SInvalidPageZipMissingPropertiesException,
            SInvalidPageTokenException, SBonitaReadException, AlreadyExistsException {
        final Properties properties = pageService.readPageZip(content);
        if (checkIfItAlreadyExists) {
            final String name = properties.getProperty(PageService.PROPERTIES_NAME);
            final SPage pageByName = pageService.getPageByName(name);
            if (pageByName != null) {
                throw new AlreadyExistsException("A page with name " + name + " already exists");
            }
        }
        return properties;
    }

    private InvalidPageZipContentException convertException(final SInvalidPageZipException e) {
        if (e instanceof SInvalidPageZipMissingPropertiesException) {
            return new InvalidPageZipMissingPropertiesException();
        }
        if (e instanceof SInvalidPageZipMissingAPropertyException) {
            return new InvalidPageZipMissingAPropertyException(
                    ((SInvalidPageZipMissingAPropertyException) e).getFields());
        }
        if (e instanceof SInvalidPageZipInconsistentException) {
            return new InvalidPageZipInconsistentException(e.getMessage(), e);
        }
        if (e instanceof SInvalidPageZipMissingIndexException) {
            return new InvalidPageZipMissingIndexException();
        }
        return new InvalidPageZipContentException(e.getMessage(), e);
    }

    public Page getPageByNameAndProcessDefinition(String name, long processDefinitionId) throws PageNotFoundException {
        try {
            final SPage sPage = pageService.getPageByNameAndProcessDefinitionId(name, processDefinitionId);
            if (sPage == null) {
                throw new PageNotFoundException(name, PageAttribute.NAME);
            }
            return convertToPage(sPage);
        } catch (final SBonitaReadException e) {
            throw new PageNotFoundException(e);
        }
    }

}

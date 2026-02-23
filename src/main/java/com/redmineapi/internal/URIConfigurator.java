package com.redmineapi.internal;

import com.redmineapi.RedmineInternalError;
import com.redmineapi.bean.Attachment;
import com.redmineapi.bean.CustomFieldDefinition;
import com.redmineapi.bean.File;
import com.redmineapi.bean.Group;
import com.redmineapi.bean.Issue;
import com.redmineapi.bean.IssueCategory;
import com.redmineapi.bean.IssuePriority;
import com.redmineapi.bean.IssueRelation;
import com.redmineapi.bean.IssueStatus;
import com.redmineapi.bean.Membership;
import com.redmineapi.bean.News;
import com.redmineapi.bean.Project;
import com.redmineapi.bean.Role;
import com.redmineapi.bean.SavedQuery;
import com.redmineapi.bean.TimeEntry;
import com.redmineapi.bean.TimeEntryActivity;
import com.redmineapi.bean.Tracker;
import com.redmineapi.bean.User;
import com.redmineapi.bean.Version;
import com.redmineapi.bean.Watcher;
import com.redmineapi.bean.WikiPage;
import com.redmineapi.bean.WikiPageDetail;

import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.message.BasicNameValuePair;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class URIConfigurator {
    private static final String URL_POSTFIX = ".json";

    private static final Map<Class<?>, String> urls = new HashMap<>();

    static {
        urls.put(User.class, "users");
        urls.put(Group.class, "groups");
        urls.put(Issue.class, "issues");
        urls.put(Project.class, "projects");
        urls.put(TimeEntry.class, "time_entries");
        urls.put(SavedQuery.class, "queries");
        urls.put(IssueStatus.class, "issue_statuses");
        urls.put(Version.class, "versions");
        urls.put(IssueCategory.class, "issue_categories");
        urls.put(Tracker.class, "trackers");
        urls.put(Attachment.class, "attachments");
        urls.put(News.class, "news");
        urls.put(IssueRelation.class, "relations");
        urls.put(Role.class, "roles");
        urls.put(Membership.class, "memberships");
        urls.put(IssuePriority.class, "enumerations/issue_priorities");
        urls.put(TimeEntryActivity.class, "enumerations/time_entry_activities");
        urls.put(Watcher.class, "watchers");
        urls.put(WikiPage.class, "wiki/index");
        urls.put(WikiPageDetail.class, "wiki");
        urls.put(CustomFieldDefinition.class, "custom_fields");
        urls.put(File.class, "files");
    }

    private final URL baseURL;

    public URIConfigurator(String host) {
        if (host == null || host.isEmpty()) {
            throw new IllegalArgumentException("The host parameter is NULL or empty");
        }
        try {
            this.baseURL = new URL(host);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Illegal host URL " + host, e);
        }
    }

    public URI createURI(String query) {
        return createURI(query, new ArrayList<>());
    }

    public URI createURI(String query, RequestParam... param) {
        return createURI(query, Arrays.asList(param));
    }

    /**
     * @param query e.g. "/issues.xml"
     * @return URI with auth parameter "key" if not in "basic auth mode.
     */
    private URI createURI(String query,
                          Collection<RequestParam> origParams) {
        var distinctParams = distinct(origParams);
        var nameValueParams = toNameValue(distinctParams);
        try {
            var builder = new URIBuilder(baseURL.toURI());
            //extra List creation needed because addParameters doesn't accept Collection<? extends NameValuePair>
            builder.addParameters(new ArrayList<>(nameValueParams));
            if (!query.isEmpty()) {
                builder.setPath((builder.getPath() == null? "" : builder.getPath()) + "/" + query);
            }
            return builder.build();
        } catch (URISyntaxException e) {
            throw new RedmineInternalError(e);
        }
    }

    static Collection<RequestParam> distinct(Collection<RequestParam> origParams) {
        return origParams
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(RequestParam::getName, a -> a, (s1, s2) -> s1))
                .values();
    }

    static Collection<NameValuePair> toNameValue(Collection<RequestParam> origParams) {
        return origParams
                .stream()
                .filter(Objects::nonNull)
                .map(p -> new BasicNameValuePair(p.getName(), p.getValue()))
                .collect(Collectors.toSet());
    }

    public URI getChildObjectsURI(Class<?> parent, String parentId,
                                  Class<?> child, RequestParam... args) {
        final String base = getConfig(parent);
        final String detail = getConfig(child);
        return createURI(base + "/" + parentId + "/" + detail + URL_POSTFIX,
                args);
    }

    public URI getChildIdURI(Class<?> parent, String parentId,
                             Class<?> child, int value, RequestParam... params) {
        return this.getChildIdURI(parent, parentId, child, String.valueOf(value), params);
    }

    public URI getChildIdURI(Class<?> parent, String parentId,
                             Class<?> child, String value, RequestParam... params) {
        final String base = getConfig(parent);
        final String detail = getConfig(child);
        return createURI(base + "/" + parentId + "/" + detail +
                "/" + value + URL_POSTFIX, params);
    }

    public URI getObjectsURI(Class<?> child, RequestParam... params) {
        final String detail = getConfig(child);
        return createURI(detail + URL_POSTFIX, params);
    }

    public URI getObjectsURI(Class<?> child,
                             Collection<RequestParam> args) {
        final String detail = getConfig(child);
        return createURI(detail + URL_POSTFIX, args);
    }

    public URI getObjectURI(Class<?> object, String id, RequestParam... params) {
        final String detail = getConfig(object);
        return createURI(detail + "/" + id + URL_POSTFIX, params);
    }

    private String getConfig(Class<?> item) {
        final String guess = urls.get(item);
        if (guess == null)
            throw new RedmineInternalError("Unsupported item class "
                    + item.getCanonicalName());
        return guess;
    }

    public URI getUploadURI() {
        return createURI("uploads" + URL_POSTFIX);
    }
}

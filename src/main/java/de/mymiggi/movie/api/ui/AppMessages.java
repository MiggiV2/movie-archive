package de.mymiggi.movie.api.ui;

import io.quarkus.qute.i18n.Message;
import io.quarkus.qute.i18n.MessageBundle;

@MessageBundle(locale = "en")
public interface AppMessages
{
	@Message("en")
	String lang();

	@Message("Browse")
	String navBrowse();

	@Message("Add")
	String navAdd();

	@Message("Audit log")
	String menuAuditLog();

	@Message("API tokens")
	String menuApiTokens();

	@Message("Dark mode")
	String menuDarkMode();

	@Message("Light mode")
	String menuLightMode();

	@Message("Logout")
	String menuLogout();

	@Message("built with Quarkus Qute")
	String footerBuiltWith();

	@Message("‹ Prev")
	String pagePrev();

	@Message("Next ›")
	String pageNext();

	@Message("Page {page}")
	String pageLabel(int page);

	@Message("Cancel")
	String cancel();

	@Message("A personal Blu-ray collection")
	String homeEyebrow();

	@Message("Curated with love by")
	String homeCuratedBy();

	@Message("movies on the shelf")
	String homeMoviesOnShelf();

	@Message("Browse the collection")
	String homeBrowseCollection();

	@Message("Browse")
	String listTitle();

	@Message("Search by title…")
	String listSearchPlaceholder();

	@Message("Name")
	String listSortName();

	@Message("Year")
	String listSortYear();

	@Message("Toggle sort direction")
	String listToggleDirection();

	@Message("No movies found.")
	String listNoMovies();

	@Message("Close")
	String detailClose();

	@Message("Type")
	String detailType();

	@Message("Original")
	String detailOriginal();

	@Message("Shelf")
	String detailShelf();

	@Message("Watch & read")
	String detailWatchRead();

	@Message("Watch trailer")
	String detailWatchTrailer();

	@Message("Admin")
	String detailAdmin();

	@Message("Edit")
	String detailEdit();

	@Message("Delete")
	String detailDelete();

	@Message("Delete '{title}'? This cannot be undone.")
	String detailDeleteConfirm(String title);

	@Message("Add movie")
	String formTitleAdd();

	@Message("Edit movie")
	String formTitleEdit();

	@Message("‹ Back to Browse")
	String formBack();

	@Message("New entry")
	String formEyebrowNew();

	@Message("Edit entry")
	String formEyebrowEdit();

	@Message("Add a Movie")
	String formHeadingAdd();

	@Message("Edit Movie")
	String formHeadingEdit();

	@Message("Admin only")
	String formAdminOnly();

	@Message("Title")
	String formFieldTitle();

	@Message("e.g. Blade Runner 2049")
	String formTitlePlaceholder();

	@Message("Year")
	String formFieldYear();

	@Message("Type")
	String formFieldType();

	@Message("Shelf / Block")
	String formFieldBlock();

	@Message("e.g. Block A1 · 5")
	String formBlockPlaceholder();

	@Message("Original name")
	String formFieldOriginal();

	@Message("Original-language title (optional)")
	String formOriginalPlaceholder();

	@Message("External ID")
	String formFieldExternalId();

	@Message("Leave empty to auto-detect from title & year.")
	String formExternalIdHint();

	@Message("Wikipedia URL")
	String formFieldWiki();

	@Message("Add to archive")
	String formSubmitAdd();

	@Message("Save changes")
	String formSubmitSave();

	@Message("Required field")
	String formRequired();

	@Message("Audit log")
	String auditTitle();

	@Message("Changes made by users")
	String auditSubtitle();

	@Message("No audit entries.")
	String auditEmpty();

	@Message("When")
	String auditColWhen();

	@Message("Action")
	String auditColAction();

	@Message("User")
	String auditColUser();

	@Message("Detail")
	String auditColDetail();

	@Message("API tokens")
	String tokensTitle();

	@Message("Personal access tokens for the API")
	String tokensSubtitle();

	@Message("Token \"{name}\" created")
	String tokensCreated(String name);

	@Message("Copy your secret now — it is shown only once and cannot be retrieved again.")
	String tokensCopyNow();

	@Message("Copy")
	String tokensCopy();

	@Message("New token name")
	String tokensNewName();

	@Message("e.g. laptop-script")
	String tokensNamePlaceholder();

	@Message("Create")
	String tokensCreate();

	@Message("You have no API tokens yet.")
	String tokensEmpty();

	@Message("Name")
	String tokensColName();

	@Message("Role")
	String tokensColRole();

	@Message("Created")
	String tokensColCreated();

	@Message("Last used")
	String tokensColLastUsed();

	@Message("Revoke")
	String tokensRevoke();

	@Message("Revoke token '{name}'? This cannot be undone.")
	String tokensRevokeConfirm(String name);
}

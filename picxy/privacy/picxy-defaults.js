// PICXY Browser — privacy & product default preferences
// (appended to browser/app/profile/firefox.js by scripts/phase1.sh)
// Policy: SPEC §26–33 — no telemetry, no sponsored content, no hidden
// background communication, suggestions only ever local unless the user
// explicitly enables an external service.

// --- data reporting: OFF ---
pref("datareporting.policy.dataSubmissionEnabled", false);
pref("datareporting.healthreport.uploadEnabled", false);
pref("datareporting.healthreport.service.enabled", false);
pref("toolkit.telemetry.enabled", false);
pref("toolkit.telemetry.unified", false);
pref("toolkit.telemetry.archive.enabled", false);
pref("toolkit.telemetry.server", "data:");
pref("toolkit.telemetry.reportingpolicy.firstRun", false);
pref("toolkit.telemetry.newProfilePing.enabled", false);
pref("toolkit.telemetry.updatePing.enabled", false);
pref("toolkit.telemetry.bhrPing.enabled", false);
pref("toolkit.telemetry.firstShutdownPing.enabled", false);

// --- crash report uploads: OFF (no hidden uploads) ---
pref("browser.crashReports.autosubmit2", false);
pref("browser.crashReports.autosubmit2.enabled", false);

// --- experiments / studies / remote messaging: OFF ---
pref("app.normandy.enabled", false);
pref("app.normandy.api_url", "data:," + "");
pref("messaging-system.rsexperiment.enabled", false);
pref("browser.newtabpage.activity-stream.feeds.telemetry", false);
pref("browser.newtabpage.activity-stream.telemetry", false);

// --- sponsored / promotional new-tab content: OFF ---
pref("browser.newtabpage.activity-stream.feeds.section.topstories", false);
pref("browser.newtabpage.activity-stream.showSponsored", false);
pref("browser.newtabpage.activity-stream.showSponsoredTopSites", false);
pref("browser.newtabpage.activity-stream.default.sites", "");
pref("extensions.pocket.enabled", false);
pref("browser.newtabpage.activity-stream.feeds.recommendationprovider", false);

// --- search & URL suggestions never leave the machine by default (SPEC §13/§29) ---
pref("browser.urlbar.suggest.searches", false);
pref("browser.search.suggest.enabled", false);
pref("browser.urlbar.suggest.quicksuggest.sponsored", false);
pref("browser.urlbar.suggest.quicksuggest.nonsponsored", false);

// --- background connectivity probes: OFF (SPEC §28 no undisclosed connections) ---
pref("network.connectivity-service.enabled", false);

// --- updates are user-initiated by default (SPEC §29) ---
pref("app.update.auto", false);
pref("app.update.silent", false);

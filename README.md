# SIMA Store Experimental

M2 dependency identification experiment. This is a local educational Android test, not a production app.

Compare jsoup 1.14.3 and 1.15.3 for CVE-2022-36033. The latter is a control for this CVE only, not a current security baseline. See the [advisory](https://github.com/advisories/GHSA-gp7f-rwcx-9369).

CI checks original JAR metadata, records resolved versions and builds two APKs containing a benign HTML parsing demo. Android execution and CVE-specific behavioral validation remain separate acceptance gates.

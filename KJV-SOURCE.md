# KJV source

The bundled KJV comes from AutomatedBusinessProcesses/Gods-Word, `God's Word/kjv.txt`, Git blob `eb93466119960660f18202a6ac54fba22c670ea6`.

SHA-256 of the original UTF-8 file: `b33f24633d03ebc87ec824bba610c8e3a1827a578ab1951910fbc0ab22340b58`.

The upstream project identifies eBible.org/CrossWire's `eng-kjv2006`, the standardized 1769 King James (Authorized) Version, as its source. The file contains 66 books, 1,189 chapters and 31,102 verses. Modern publisher notes, artwork, recordings and Strong's numbers are not included.

Rebuild with `python3 scripts/import-kjv.py --output app/src/main/assets/kjv.xml`, using authenticated GitHub CLI access to the pinned source, or pass `--source /path/to/kjv.txt`. The importer rejects different source bytes and invalid or duplicate verse addresses.

The generated KJV data is not committed to this public repository. It is installed with the app, alongside WEB, so no separate text download or network request is required in the reader. Translation is a saved Settings option. Existing account sign-in and synchronization remain available.

The historic text is public domain in the United States. UK Crown rights are separate. Before distributing this release, exclude the United Kingdom in the app store availability settings. The store restriction applies to the whole app package, which includes both texts. Do not publish an unrestricted direct download of the package or generated KJV asset.

Source rights information: https://www.ebible.org/find/show.php?id=eng-kjv2006

Cambridge notice: https://assets.cambridge.org/97805212/28626/copyright/9780521228626_copyright_info.pdf

Build with JDK 17: `JAVA_HOME=/path/to/jdk17 ./gradlew --no-daemon --max-workers=2 :app:assembleDebug :app:bundleRelease`. Release signing uses the existing ignored `signing.properties` or `QUICKBIBLE_STORE_PASSWORD` and `QUICKBIBLE_KEY_PASSWORD` environment variables, with the existing ignored upload keystore. Never commit signing passwords or the keystore.

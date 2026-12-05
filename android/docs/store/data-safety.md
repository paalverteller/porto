# Data safety

Porto does not collect data and does not transmit data.

| Question | Answer |
|---|---|
| Does the app collect or share user data? | No |
| Is data encrypted in transit? | Not applicable. The app has no network permission and no network code. |
| Can users request deletion? | History and local copies are deleted in the app. Uninstall removes the rest. |
| Data types | None sold, none shared, none collected. |

Optional beta report: the user creates a JSON file and chooses where to send it with the system share sheet. The file contains counters only (opens by format, errors by type, days since install). It does not contain file names, paths, URIs, or document text.

Share button: the user taps it to send the open document through the system share sheet to an app the user picks. Porto first copies the file into its private cache (`cache/shared/`, replaced on the next share) and sends nothing itself. The receiving app's own policy applies.

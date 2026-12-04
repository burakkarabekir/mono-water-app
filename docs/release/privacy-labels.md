# Privacy labels

Answers for the stores' privacy forms, for the app as built: no network use, no account, no third-party SDK that collects data.

## App Store - App Privacy

- Do you or your third-party partners collect data from this app? **No.**
- Result shown on the listing: "Data Not Collected".

## Google Play - Data safety

- Does your app collect or share any of the required user data types? **No.**
- Is all of the user data collected by your app encrypted in transit? Not applicable (nothing is collected).
- Do you provide a way for users to request that their data is deleted? Not applicable; data exists only on the device.

## Other declarations

- Ads: none.
- Android permissions: `POST_NOTIFICATIONS` and `VIBRATE`. There is no `INTERNET` permission, so the app cannot reach the network.
- iOS: no tracking, no usage-description keys.
- Encryption (App Store export compliance): the app uses no encryption of its own.

These answers stop being true the moment a crash reporter, analytics or any network call is added. Change this file, the policy and both store forms in the same change.

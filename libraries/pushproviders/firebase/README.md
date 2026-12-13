# Firebase configuration

The app reads an ignored local `app/google-services.json` through the Google Services Gradle plugin. Register the release application ID from `BuildTimeConfig` in your own Firebase project, then download its Android configuration. Upstream Firebase resources have been removed.

Set `NO_MEDIA_PUSH_GATEWAY_URL` (or Gradle property `noMediaPushGatewayUrl`) to your HTTPS Matrix push gateway endpoint when building Gplay. Deployment URLs and Firebase project identifiers belong in private local configuration, never tracked source or public documentation. Gplay pre-build validation rejects a missing or invalid endpoint. F-Droid uses UnifiedPush and needs no Firebase configuration.

Server service-account credentials must stay on the gateway, outside source control and the APK. Release signing credentials also remain external. Never publish actual deployment configurations or build logs containing private endpoints.

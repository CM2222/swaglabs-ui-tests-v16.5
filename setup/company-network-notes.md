# Company network and repository notes

This repo may need outbound access for:
- Maven Wrapper distribution download on first use
- Maven dependency/plugin downloads from configured repositories
- Selenium Manager metadata and driver downloads on the first local browser session

In enterprise environments, setup may also require:
- proxy environment variables
- certificate trust chain installation
- internal artifact mirror configuration
- VPN access
- allow-listing browser-vendor metadata/download endpoints used by Selenium Manager

Useful environment variables:
- `MVNW_REPOURL` to route wrapper distribution downloads through an internal Maven proxy or repository manager
- `MVNW_USERNAME` and `MVNW_PASSWORD` if the wrapper distribution itself requires basic authentication
- `SE_CACHE_PATH` to relocate the Selenium Manager cache
- `SE_OFFLINE=true` only when the required drivers are already cached locally

These concerns belong to platform/onboarding policy more than to Selenium test logic.

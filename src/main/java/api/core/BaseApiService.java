package api.core;

import config.FrameworkConfig;

public class BaseApiService {

    protected final RestClient restClient;

    public BaseApiService() {
        this(new RestClient(FrameworkConfig.APP_URL));
    }

    public BaseApiService(String url) {
        this(new RestClient(url));
    }

    public BaseApiService(RestClient restClient) {
        this.restClient = restClient;
    }
}

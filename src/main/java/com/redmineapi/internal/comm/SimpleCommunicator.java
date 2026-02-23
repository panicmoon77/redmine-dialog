package com.redmineapi.internal.comm;

import org.apache.http.HttpRequest;
import com.redmineapi.RedmineException;

public interface SimpleCommunicator<T> {
	/**
	 * Performs a request.
	 * 
	 * @return the response body.
	 */
	T sendRequest(HttpRequest request) throws RedmineException;

}

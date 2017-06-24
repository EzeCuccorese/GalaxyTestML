package com.cuccorese.galaxy.util.errors;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;

import com.cuccorese.galaxy.exceptions.ApiException;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

/**
 * Any {@link ApiException} is translated to this class in order to be serialized and reported to the client
 * 
 * @author Ezequiel
 *
 */
public class RestError {

	/**
	 * The HTTP status code reported to the client as a result of the operation
	 */
	@JsonSerialize(using = HttpStatusCodeSerializer.class)
	public HttpStatus status;

	/**
	 * Why the API call failed
	 */
	@JsonInclude(value = Include.NON_NULL)
	private ErrorType errorType;

	@JsonInclude(value = Include.NON_NULL)
	private String path;

	@JsonInclude(value = Include.NON_NULL)
	private Date time;

	/**
	 * A verbose description of the problem
	 */
	@JsonInclude(value = Include.NON_NULL)
	private String description;

	public RestError(HttpStatus status, ErrorType errorType, String exceptionDescription, String apiErrorDescription,
			Date time, String path) {
		this.status = status;
		this.errorType = errorType;
		this.description = StringUtils.isNotEmpty(exceptionDescription)
				? exceptionDescription + " - " + apiErrorDescription : apiErrorDescription;
		this.time = time;
		this.path = path;
	}

	public HttpStatus getStatus() {
		return status;
	}

	public void setStatus(HttpStatus status) {
		this.status = status;
	}

	public ErrorType getErrorType() {
		return errorType;
	}

	public void setErrorType(ErrorType errorCode) {
		this.errorType = errorCode;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public Date getTime() {
		return time;
	}

	public void setTime(Date time) {
		this.time = time;
	}

}

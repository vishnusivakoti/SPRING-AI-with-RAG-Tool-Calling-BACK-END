package com.example.springai_rag.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class DevOpesTools {

	
	@Tool(description = "Get the current deployment status of a microservice in a specific environment")
	public String getDeploymentStatus(@ToolParam(description = "Name of the microservice or service") String serviceName,
									@ToolParam(description = "Environment (e.g., production, staging)") String environment) {
		System.out.println("getDeploymentStatus called input: "+serviceName+", "
				+environment);
		
		return "Deployment status for service '"+serviceName+"' in environment '"+environment+
				"': Service is running with 5 pods, all healthy. Last deployment was successful.";
	}
	
	@Tool(description = "Trigger a rolling restart of a microservice in a given environment")
	public String restartService(@ToolParam(description = "Name of the microservice or service") String serviceName,
			@ToolParam(description = "Environment (e.g., production, staging)") String environment) {
		System.out.println("restartService called input: "+serviceName+", "+environment);
		return "Rolling restart of service '"+serviceName+"' in environment '"+environment+"' initiated."
				+ "All pods will ne restarted sequentially to ensure zero downtime.";
	}
	
}

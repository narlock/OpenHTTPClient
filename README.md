# OpenHTTPClientUI
A simple, open source, developer-focused HTTP client for API development. 

## Dependencies
- Java 17
- Maven
- [Jackson Databind](https://github.com/FasterXML/jackson-databind)
  - Utilizes JSON properties for reading and writing settings files as well as formatting output.
- [RSyntaxTextArea](https://github.com/bobbylight/RSyntaxTextArea)
  - Used to provide clean text area for creating request bodies and providing syntax highlighting.
- [JavaFX](https://openjfx.io/)
  - Used for providing a Web interface for the "Render" output option. Java Swing is used as the main graphical interface for the project.

## Features

### Create and Execute HTTP requests
The primary feature of OpenHTTPClientUI is to provide a simple graphical interface for constructing and executing HTTP requests. Inside of the main input panel, users can choose what kind of HTTP request they want to make, define their request URL, authorization properties, headers, and query parameters.

![Demo GET request](img/get.png)

![Demo POST request](img/post.png)

### Explorer
The explorer is on the left side of the main application. It serves the purpose of allowing users to navigate between their HTTP requests. The explorer supports two modes:
1. Group (group or collection of HTTP requests within the selected workspace - default workspace if not defined)
   - Groups have the ability to save "group variables" that can be used within the requests inside the specified group. Clicking on the group or directory inside of the Explorer pane will display the shared attributes within the requests (authorization, variables)
2. History (view history of sent HTTP requests from current session)

### Import and Export Request Groups
Groups of Requests can be imported and exported allowing users to share their Request Groups.

### Authorization
The following are supported natively for building the Authorization headers:

1. Inherit from Group
2. No auth
3. API Key (provide `key` and `value` attributes)
4. Bearer Token (provide the `token` attribute)
5. Basic Auth (provide the `username` and `password` attributes)

## Future Features

### Import Request Directory from OpenAPI Specification
Generate a list of requests inside a directory by simply importing an OpenAPI specification.

### "OAuth 2.0" authorization type
As of v1.0.0, authorization is done through providing the proper credentials. Creating OAuth 2.0 as an authorization type would allow users to automatically generate new tokens when they make a request by retrieving new tokens after they have expired.

### Curl request snippet
Under the hood, OpenHTTPClientUI utilizes Java's [HttpClient](https://docs.oracle.com/en/java/javase/11/docs/api/java.net.http/java/net/http/HttpClient.html) class. This program offers a translation that can format the request to the curl equivalent, allowing users to utilize the Curl Snippet for further development.

### Terminal UI
In the future, `httpui` should be a function that can be called in the terminal that will provide a keyboard-driven interface for using OpenHTTPClientUI. It should provide the same functionality as the main desktop application.
# KEN Group 13 - Project 2-1 (KEN2300)

Welcome to the GitLab repository for Project 2-1!

### Useful links

- [Code](https://gitlab.maastrichtuniversity.nl/project-2-1-25-26/dsai/team_13)
- [Issue Board](https://gitlab.maastrichtuniversity.nl/project-2-1-25-26/dsai/team_13/-/boards)
- [Issue List](https://gitlab.maastrichtuniversity.nl/project-2-1-25-26/dsai/team_13/-/issues)
- [Merge Requests](https://gitlab.maastrichtuniversity.nl/project-2-1-25-26/dsai/team_13/-/merge_requests)
- [Milestones](https://gitlab.maastrichtuniversity.nl/project-2-1-25-26/dsai/team_13/-/milestones)

### Project Deadlines

- **Phase 1** - TBA
- **Phase 2** - TBA
- **Phase 3** - TBA

### Running the project

##### From VSCode

Ensure the [Java Extension Pack](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack) is installed. Open the folder containing the project using VSCode, and wait for the Maven integration plugin to load. A tab called `Maven` will appear. Expand it, and navigate to `app > Plugins > javafx > run` and click on the Play button next to it.

##### From Intellij Idea

Open the folder containing the project in Idea. In the top right corner, expand the dropdown, and select `Edit Configurations`. Click on the + in the top left to create a new Run Configuration, and select maven in the new dropdown. Once the run configuration has been created, give it a name you like. Under run, edit the `Command Line` field to say `javafx:run`. Press apply and OK. Select the run configuration from the dropdown, and press the green play button.

##### From the terminal

Ensure Java is installed on your system.

###### Windows

Open a terminal in the folder containing the project. Use the following command.

```bash
./mvnw.cmd javafx:run
```

###### MacOS & Linux

Open a terminal in the folder containing the project. Use the following command.

```bash
./mvnw javafx:run
```

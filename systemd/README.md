# Files and instructions for running Spring Boot backend as a systemd service
`company-brain-backend.service` file describes the systemd service.

`company-brain-backend.env` file defines environmental variables used by the service (Spring Boot application uses these to set up the database connection for example).

`company-brain-backend.service` should be placed in directory that systemd can read services from, for example `/etc/systemd/system`.

The default service expects to find the backend jar from `/opt/company-brain-backend/company-brain-backend.jar` and the `company-brain-backend.env` file from `/etc/company-brain-backend/company-brain-backend.env`.

The default service is defined to use user and group named `company-brain-backend`.

Make sure to reload services after making changes to the service description file: `systemctl daemon-reload`.

After the service is configured, systemd should detect it: `systemctl status company-brain-backend.service`.

You can now control the backend lifecycle using systemd commands.



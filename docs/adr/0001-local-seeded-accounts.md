# Local seeded accounts instead of university SSO or registration

Campus Room Booking needs known **Users** with a **Role** before Restricted rooms and Booker-only cancellation can be enforced. For the MVP, accounts are local with form login: one seeded **Student** and one seeded **Staff** account, documented credentials, no self-registration, and no account-management UI. University SSO integration is out of scope for this local H2 app, and open registration would let anyone claim the Staff **Role**; seeded accounts keep Role assignment trustworthy while making the app usable immediately.

## Considered Options

- **University SSO / LDAP**: the realistic production source of Roles, but it needs an identity provider and credentials this project does not have.
- **Open registration with role choice**: simplest sign-up, but lets any user self-assign Staff and defeats Restricted rooms.
- **Staff-managed accounts / invite codes**: trustworthy provisioning, but adds account administration screens before the booking flow is solid; a likely next ticket.

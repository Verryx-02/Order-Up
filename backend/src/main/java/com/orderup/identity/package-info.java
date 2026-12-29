/**
 * Users, roles, login and passwords.
 *
 * <p>The types in this package are what the other modules can use. They are few on purpose: the security layer already
 * gives each request the user ID and the roles, so no module calls identity to know who the user is.
 *
 * <p>What people do does not belong here, because no module calls it: register, log in, change the password, assign
 * roles. It goes in a sub-package, behind a REST controller.
 */
package com.orderup.identity;

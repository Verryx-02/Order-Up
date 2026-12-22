/**
 * Deliberately broken modules for {@code ModularityTest}, not part of Order Up.
 * <p>
 * Two fake modules, {@code capacity} and {@code inventory}: {@code inventory} uses a class from
 * the internal sub-package of {@code capacity}, which Spring Modulith must reject.
 * It lives outside {@code com.orderup} and in the test sources, so it never touches the real modules.
 */
package fixtures.brokenmodules;

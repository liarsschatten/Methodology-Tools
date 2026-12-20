/**
 * Public API of Methodology Tools.
 *
 * <p>Addons register {@link com.methodology.tools.api.HeadTier}s,
 * {@link com.methodology.tools.api.SupplementaryModule}s and {@link com.methodology.tools.api.ToolType}s
 * into the registries listed in {@link com.methodology.tools.api.MethodologyRegistries}, and assign modules
 * to tool types through the item tags described in {@link com.methodology.tools.api.MethodologyTags}.
 * Everything outside this package, except the item classes in {@code com.methodology.tools.item},
 * is an implementation detail.
 */
package com.methodology.tools.api;

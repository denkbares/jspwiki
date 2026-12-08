/*
    Licensed to the Apache Software Foundation (ASF) under one
    or more contributor license agreements.  See the NOTICE file
    distributed with this work for additional information
    regarding copyright ownership.  The ASF licenses this file
    to you under the Apache License, Version 2.0 (the
    "License"); you may not use this file except in compliance
    with the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing,
    software distributed under the License is distributed on an
    "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
    KIND, either express or implied.  See the License for the
    specific language governing permissions and limitations
    under the License.
 */

package org.apache.wiki.api;

import org.apache.commons.lang3.StringUtils;


/**
 *  Contains release and version information.  You may also invoke this class directly, in which case it prints
 *  out the version string.  This is a handy way of checking which JSPWiki version you have - just type from a command line:
 *  <pre>
 *  % java -cp JSPWiki.jar org.apache.wiki.api.Release
 *  2.5.38
 *  </pre>
 *  <p>
 *  As a historical curiosity, this is the oldest JSPWiki file.  According to the CVS history, it dates from 6.7.2001, and it really hasn't
 *  changed much since.
 *  </p>
 *  @since  1.0
 */
public final class Release {

    private static final String VERSION_SEPARATORS = ".-";

    /**
     *  This is the default application name.
     */
    public static final String     APPNAME       = "JSPWiki";

    /**
     *  The Maven version of this build, in the denkbares scheme &lt;year&gt;.&lt;release&gt;[.&lt;fix&gt;][-SNAPSHOT]
     *  (e.g. 2026.9-SNAPSHOT, 2026.9, 2026.9.1). It is kept equal to the version in the POMs, so a version bump that
     *  replaces the version string updates it as well; ReleaseTest fails the build if the two differ. The numbers below
     *  are derived from it. Being numerical, the comparisons order the former Apache versions (3.0.0, 3.0.1) before
     *  2026.9, and 2026.9 before 2026.10 and 2027.1.
     */
    private static final String    MAVEN_VERSION = "2026.9-SNAPSHOT";

    private static final int[]     NUMBERS       = numbers( MAVEN_VERSION );

    /** The JSPWiki major version, the year in the denkbares scheme. */
    public static final int        VERSION       = NUMBERS[ 0 ];

    /** The JSPWiki revision, the release within the year in the denkbares scheme. */
    public static final int        REVISION      = NUMBERS[ 1 ];

    /** The minor revision, the fix number in the denkbares scheme (0 if the version has none). */
    public static final int        MINORREVISION = NUMBERS[ 2 ];

    /** The build number/identifier.  This is a String as opposed to an integer, just so that people can add other identifiers to it.
     * The build number is incremented every time a committer checks in code, and reset when a release is made.
     *  <p>
     *  If you are a person who likes to build his own releases, we recommend that you add your initials to this
     *  identifier (e.g. "13-jj", or "49-aj").
     *  <p>
     *  If the build identifier is empty, it is not added.
     */
    public static final String     BUILD         = "";

    /**
     *  This is the generic version string you should use when printing out the version: the Maven version, e.g.
     *  "2026.9-SNAPSHOT", followed by BUILD if that is not empty.
     */
    public static final String     VERSTR        = MAVEN_VERSION + BUILD;

    /** Private constructor prevents instantiation. */
    private Release() {
    }

    /** The first three numbers of a version string, missing ones as 0, e.g. 2026.9-SNAPSHOT gives 2026, 9, 0. */
    private static int[] numbers( final String version ) {
        final int[] numbers = new int[ 3 ];
        final String[] components = StringUtils.split( version, VERSION_SEPARATORS );
        for( int i = 0; i < numbers.length && i < components.length && StringUtils.isNumeric( components[ i ] ); i++ ) {
            numbers[ i ] = Integer.parseInt( components[ i ] );
        }
        return numbers;
    }

    /**
     *  The numbers of a requested version. Missing components count as equal to this release's, and so do those after
     *  the first non-numeric one, e.g. the fix number of 2026.9-SNAPSHOT.
     *
     *  @throws IllegalArgumentException If the version does not start with a number.
     */
    private static int[] requested( final String version ) throws IllegalArgumentException {
        final int[] requested = { VERSION, REVISION, MINORREVISION };
        final String[] components = StringUtils.split( version, VERSION_SEPARATORS );
        if( components.length > 0 && !StringUtils.isNumeric( components[ 0 ] ) ) {
            throw new IllegalArgumentException( "Not a version: " + version );
        }
        for( int i = 0; i < requested.length && i < components.length && StringUtils.isNumeric( components[ i ] ); i++ ) {
            requested[ i ] = Integer.parseInt( components[ i ] );
        }
        return requested;
    }

    /**
     *  This method is useful for templates, because hopefully it will not be inlined, and thus any change to version number does not
     *  need recompiling the pages.
     *
     *  @since 2.1.26.
     *  @return The version string (e.g. 2.5.23).
     */
    public static String getVersionString() {
        return VERSTR;
    }

    /**
     *  Returns true, if this version of JSPWiki is newer or equal than what is requested.
     *
     *  @param version A version parameter string (a.b.c-something). B and C are optional.
     *  @return A boolean value describing whether the given version is newer than the current JSPWiki.
     *  @since 2.4.57
     *  @throws IllegalArgumentException If the version string could not be parsed.
     */
    public static boolean isNewerOrEqual( final String version ) throws IllegalArgumentException {
        if( version == null ) {
        	return true;
        }
        final int[] requested = requested( version );
        final int reqVersion       = requested[ 0 ];
        final int reqRevision      = requested[ 1 ];
        final int reqMinorRevision = requested[ 2 ];

        if( VERSION == reqVersion ) {
            if( REVISION == reqRevision ) {
                if( MINORREVISION == reqMinorRevision ) {
                    return true;
                }
                return MINORREVISION > reqMinorRevision;
            }
            return REVISION > reqRevision;
        }
        return VERSION > reqVersion;
    }

    /**
     *  Returns true, if this version of JSPWiki is older or equal than what is requested.
     *
     *  @param version A version parameter string (a.b.c-something)
     *  @return A boolean value describing whether the given version is older than the current JSPWiki version
     *  @since 2.4.57
     *  @throws IllegalArgumentException If the version string could not be parsed.
     */
    public static boolean isOlderOrEqual( final String version ) throws IllegalArgumentException {
        if( version == null ) {
        	return true;
        }

        final int[] requested = requested( version );
        final int reqVersion       = requested[ 0 ];
        final int reqRevision      = requested[ 1 ];
        final int reqMinorRevision = requested[ 2 ];

        if( VERSION == reqVersion ) {
            if( REVISION == reqRevision ) {
                if( MINORREVISION == reqMinorRevision ) {
                    return true;
                }
                return MINORREVISION < reqMinorRevision;
            }
            return REVISION < reqRevision;
        }
        return VERSION < reqVersion;
    }

    /**
     *  Executing this class directly from command line prints out the current version.  It is very useful for
     *  things like different command line tools.
     *  <P>Example:
     *  <PRE>
     *  % java org.apache.wiki.api.Release
     *  1.9.26-cvs
     *  </PRE>
     *
     *  @param argv The argument string.  This class takes in no arguments.
     */
    public static void main( final String[] argv ) {
        System.out.println( VERSTR );
    }

}

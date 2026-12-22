package io.github.alantcote.fxutilities.javafx.scene.control;

import java.nio.file.DirectoryStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;

import javafx.collections.ObservableList;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.TreeItem;

/**
 * A {@link TreeItem} to be used with {@link PathTreeView}.
 */
public class PathTreeItem extends TreeItem<Path> {

	/**
	 * This item's child items.
	 */
	protected ObservableList<TreeItem<Path>> childItems = null;

	/**
	 * The truth-value of the assertion, "This item's children have been
	 * loaded."
	 */
	private boolean childrenLoaded = false;

	/**
	 * The path wrapped by this item.
	 */
	protected Path myPath = null;

	/**
	 * The Scene whose cursor is to be manipulated.
	 */
	protected Scene scene = null;

	/**
	 * Construct a new object.
	 * 
	 * @param aValue the {@link Path} represented by this {@link TreeItem}.
	 * 
	 */
	public PathTreeItem(Path aValue) {
		super(aValue);

		myPath = aValue;

		childItems = super.getChildren();
	}

	/**
	 * Construct a new object.
	 * 
	 * This constructor is especially useful if it is desirable to show a WAIT
	 * cursor while loading children.
	 * 
	 * @param aValue the {@link Path} represented by this {@link TreeItem}.
	 * @param scene  the scene on which to manipulate the cursor when loading
	 *               children.
	 */
	public PathTreeItem(Path aValue, Scene scene) {
		this(aValue);

		this.scene = scene;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public ObservableList<TreeItem<Path>> getChildren() {
//		System.out.println("getChildren(): myPath == " + myPath);

		if (!childrenLoaded) {
			// need to load the children
			// scene-wide busy cursor
			setBusyCursor();

			childItems.clear();

			if (myPath == null) {
				// super-root synthetic node
				// maybe should handle this possibility in the Task
				Iterable<Path> fsRoots =
						FileSystems.getDefault().getRootDirectories();

				for (Path aRoot : fsRoots) {
					childItems.add(newPathTreeItem(aRoot));
				}
			} else {
				// collect the files in the myPath directory.
				try (DirectoryStream<Path> stream =
						Files.newDirectoryStream(myPath)) {
					for (Path p : stream) {
						childItems.add(newPathTreeItem(p));
					}
				} catch (Exception e) {
					// permission problems, etc. – decide how to handle
					e.printStackTrace();
				}
			}

			// remember that the children have been loaded
			childrenLoaded = true;

			// scene-wide normal cursor
			if (scene != null) {
				restoreCursor();
			}
		}

		return super.getChildren();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean isLeaf() {
		/*
		 * ObservableList<TreeItem<Path>> kids = getChildren();
		 * 
		 * return kids == null || kids.size() < 1;
		 */
		boolean result = true;
		
		if (childrenLoaded && childItems != null && !childItems.isEmpty()) {
			result = false;
		} else {
			if (myPath == null || myPath.toFile().isDirectory()) {
				result = false;
			}
		}
		
		return result;
	}

	/**
	 * A factory for tree items.
	 * 
	 * @param aFile the {@link Path} wrapped by a new tree item.
	 * @return the new tree item.
	 */
	protected PathTreeItem newPathTreeItem(Path aFile) {
		PathTreeItem pti = null;

		if (scene == null) {
			pti = new PathTreeItem(aFile);
		} else {
			pti = new PathTreeItem(aFile, scene);
		}

		return pti;
	}

	/**
	 * Restore the mouse cursor to its normal appearance.
	 */
	protected void restoreCursor() {
		if (scene != null) {
			scene.setCursor(Cursor.DEFAULT);
		}
	}

	/**
	 * Set the mouse cursor to its busy appearance.
	 */
	protected void setBusyCursor() {
		if (scene != null) {
			scene.setCursor(Cursor.WAIT);
		}
	}
}
